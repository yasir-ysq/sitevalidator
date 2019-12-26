package com.cocacola.analytics.sitevalidator.service;

import java.io.File;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.ejb.Stateless;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLSession;

import org.jsoup.Connection.Response;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cocacola.analytics.sitevalidator.dto.GTMTagDTO;
import com.cocacola.analytics.sitevalidator.dto.OneTrustTagDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagRequestDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;
import com.cocacola.analytics.sitevalidator.enums.HttpResponseStatusCode;
import com.sun.mail.util.SocketConnectException;

@Stateless
public class ValidateTagServiceImpl implements ValidateTagService {

	private static final int DEFAULT_TIMEOUT_SECONDS = 8;

	private static Logger LOGGER = LoggerFactory.getLogger(ValidateTagServiceImpl.class);

	static String INPUT_FILE_PATH = "src/main/resources/sites.txt";
	static String OUTPUT_FILE_PATH = "output/export_%s.csv";
	static String GTM_TAG_VALIDATE_1 = "www.googletagmanager.com/gtm.js";
	static String GTM_TAG_VALIDATE_2 = "www.google-analytics.com/analytics.js";
	static String GTM_REGEX = "GTM-\\w+";
	static String ONE_TRUST_CDN_VALIDATE = "https://cdn.cookielaw.org/consent";
	static String ONE_TRUST_NON_CDN_VALIDATE = "https://optanon.blob.core.windows.net/consent";
	static String ONE_TRUST_GTM_VALIDATE = "OneTrustGroupsUpdated";
	static String HEADER = "URL, Response Code, OT script, OT Source Type, OT parent tag, Duplictae OT script, Duplictae OT Source Type, Duplictae OT parent tag, GTM tag present, GMT ID, GTM parent tag, GTM tag follows OT tag, Duplicate GTM tag present, Duplicate GTM Tag Id, Duplicate GTM parent tag,GTM tag follows OT tag\n";
	static String ANONYMIZE_IP_REGEX = "(?i)anonymize_?ip[^a-z]+(true|1|!0)";

	public List<ValidateTagResponseDTO> validateTagsFromInputString(final ValidateTagRequestDTO validateTagRequestDTO) {

		if (validateTagRequestDTO.getRawURLs() != null) {
			validateTagRequestDTO.setUrls(
					Arrays.asList(Arrays.stream(validateTagRequestDTO.getRawURLs().split(",")).map(String::trim).toArray(String[]::new)));
		}
		List<ValidateTagResponseDTO> response = validateTags(validateTagRequestDTO);
		return response;
	}

	private List<ValidateTagResponseDTO> validateTags(ValidateTagRequestDTO validateTagRequestDTO) {

		Instant start = Instant.now();
		LOGGER.info("Crawler Started....");
		List<String> urls = validateTagRequestDTO.getUrls();
		List<ValidateTagResponseDTO> validateTagResponseDTOs = new ArrayList<ValidateTagResponseDTO>();
		
		int numThreads = Runtime.getRuntime().availableProcessors();
		LOGGER.info("Available processors...." + numThreads);
		ExecutorService executorService = Executors.newFixedThreadPool(numThreads);
		
		for (String url : urls) {
			executorService.submit(() -> {
				try {
					enableSSLSocket();
					ValidateTagResponseDTO validateTagResponseDTO = crawlURL(url, validateTagRequestDTO.getSingleURLCrawlTimeout());
					// If site not found try different options
					if (validateTagResponseDTO.getResponseCode().equals(HttpResponseStatusCode.URL_NOT_ACTIVE.getResponseCode())) {
						validateTagResponseDTO = tryAlternateURLs(url, validateTagRequestDTO.getSingleURLCrawlTimeout());
					}
					validateTagResponseDTOs.add(validateTagResponseDTO);
				} catch (Exception x) {
					LOGGER.error("Exception: " + x.getCause());
				}
			});
		}

		executorService.shutdown();

		try {
			executorService.awaitTermination(240, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			LOGGER.error("Exception Timeout occurred: " + e.getCause());
		}

		Instant finish = Instant.now();
		double timeElapsed = (double) Duration.between(start, finish).toMillis() / 1000;
		LOGGER.info("Crawler finished....Took time (seconds) : " + timeElapsed);

		return validateTagResponseDTOs;

	}

	private static ValidateTagResponseDTO tryAlternateURLs(String siteURL, final Integer timeout) throws IOException {

		ValidateTagResponseDTO validateTagResponseDTO = new ValidateTagResponseDTO();
		String url = null;
		if (siteURL.startsWith("https://")) {
			// try http
			validateTagResponseDTO = crawlURL(siteURL.replace("https://", "http://"), timeout);
			// if http also fails then try removing or adding www
			if (validateTagResponseDTO.getResponseCode().equals(HttpResponseStatusCode.URL_NOT_ACTIVE.getResponseCode())) {
				validateTagResponseDTO = siteURL.contains("://www.") ? crawlURL(url = siteURL.replace("://www.", "://"), timeout)
						: crawlURL(url = siteURL.replace("://", "://www."), timeout);
			}
		} else if (siteURL.startsWith("http://")) {
			// try https
			validateTagResponseDTO = crawlURL(siteURL.replace("http://", "https://"), timeout);
			// if https also fails then try removing or adding www
			if (validateTagResponseDTO.getResponseCode().equals(HttpResponseStatusCode.URL_NOT_ACTIVE.getResponseCode())) {
				validateTagResponseDTO = siteURL.contains("://www.") ? crawlURL(url = siteURL.replace("://www.", "://"), timeout)
						: crawlURL(url = siteURL.replace("://", "://www."), timeout);
			}
		}

		validateTagResponseDTO.setUrl(url);
		return validateTagResponseDTO;
	}

	private static ValidateTagResponseDTO crawlURL(final String siteURL, final Integer timeout) throws IOException {

		ValidateTagResponseDTO validateTagResponseDTO = new ValidateTagResponseDTO();
		validateTagResponseDTO.setUrl(siteURL);
		Integer responseCode = null;
		final Integer siteTimeout = (timeout == null || timeout.intValue() == 0) ? DEFAULT_TIMEOUT_SECONDS : timeout;

		try {
			Response response = Jsoup.connect(siteURL).followRedirects(true).ignoreHttpErrors(true).timeout(siteTimeout * 1000).execute();
			responseCode = response.statusCode();
		} catch (HttpStatusException x) {
			responseCode = HttpResponseStatusCode.HTTP_NOT_FOUND.getResponseCode();
		} catch (UnknownHostException x) {
			responseCode = HttpResponseStatusCode.URL_NOT_ACTIVE.getResponseCode();
		} catch (SSLHandshakeException x) {
			responseCode = HttpResponseStatusCode.CERTIFICATE_NOT_VALID.getResponseCode();
		} catch (SocketTimeoutException x) {
			responseCode = HttpResponseStatusCode.TIMEOUT.getResponseCode();
		}

		validateTagResponseDTO.setResponseCode(responseCode);

		// If response code is 200 then validate OT and GTM tags on site
		if (responseCode.equals(HttpResponseStatusCode.HTTP_OK.getResponseCode())) {
			Document dom = Jsoup.connect(siteURL).get();
			List<OneTrustTagDTO> oneTrustTags = validateOneTrustTag(dom, validateTagResponseDTO);
			validateTagResponseDTO.setOneTrustTagCount(oneTrustTags.size());
			validateTagResponseDTO.setOneTrustTags(oneTrustTags);
			List<GTMTagDTO> gtmTags = validateGTMTag(dom, validateTagResponseDTO);
			validateTagResponseDTO.setGtmTagCount(gtmTags.size());
			validateTagResponseDTO.setGtmTags(gtmTags);
		} else {
			validateTagResponseDTO.setOneTrustTagCount(0);
			validateTagResponseDTO.setOneTrustTags(Collections.emptyList());
			validateTagResponseDTO.setGtmTagCount(0);
			validateTagResponseDTO.setGtmTags(Collections.emptyList());
		}

		return validateTagResponseDTO;

	}

	static List<OneTrustTagDTO> validateOneTrustTag(final Document dom, final ValidateTagResponseDTO validateTagResponseDTO) {

		// OT script: URL/N/A, OT Source Type: CDN/Direct, OT parent tag: head
		List<OneTrustTagDTO> oneTrustTags = new ArrayList<OneTrustTagDTO>();
		Elements tagsUsingCDN = dom.getElementsByAttributeValueStarting("src", ONE_TRUST_CDN_VALIDATE);

		for (Element tagUsingCDN : tagsUsingCDN) {
			OneTrustTagDTO oneTrustTag = new OneTrustTagDTO();
			oneTrustTag.setOtScript(tagUsingCDN.attr("src"));
			oneTrustTag.setOtSourceType("CDN");
			oneTrustTag.setOtParentTag(tagUsingCDN.parent().tagName());

			oneTrustTags.add(oneTrustTag);
		}

		Elements tagsNotUsingCDN = dom.getElementsByAttributeValueStarting("src", ONE_TRUST_NON_CDN_VALIDATE);
		for (Element tagNotUsingCDN : tagsNotUsingCDN) {
			OneTrustTagDTO oneTrustTag = new OneTrustTagDTO();
			oneTrustTag.setOtScript(tagNotUsingCDN.attr("src"));
			oneTrustTag.setOtSourceType("Direct");
			oneTrustTag.setOtParentTag(tagNotUsingCDN.parent().tagName());

			oneTrustTags.add(oneTrustTag);

		}

		return oneTrustTags;
	}

	static List<GTMTagDTO> validateGTMTag(final Document dom, final ValidateTagResponseDTO validateTagResponseDTO) {

		// GTM tag present: True/False, GTM ID: GTM-XXXXX, GTM parent tag: head, GTM tag
		// follows OT tag: True/False
		List<GTMTagDTO> gtmTags = new ArrayList<GTMTagDTO>();
		Elements allScriptTags = dom.getElementsByTag("script");

		for (Element scriptTag : allScriptTags) {

			String gtmscriptTagData = scriptTag.data();
			if (gtmscriptTagData.contains(GTM_TAG_VALIDATE_1) || gtmscriptTagData.contains(GTM_TAG_VALIDATE_2)) {

				GTMTagDTO gtmTagDTO = new GTMTagDTO();
				Pattern pattern = Pattern.compile(GTM_REGEX);
				Matcher matcher = pattern.matcher(gtmscriptTagData);
				if (matcher.find()) {
					gtmTagDTO.setGtmId(matcher.group());
				}

				// See if anonymizeIP is turned on
				pattern = Pattern.compile(ANONYMIZE_IP_REGEX);
				matcher = pattern.matcher(gtmscriptTagData);
				if (matcher.find()) {
					gtmTagDTO.setAnonymizeIP(Boolean.TRUE);
				} else {
					gtmTagDTO.setAnonymizeIP(Boolean.FALSE);
				}

				// Parent tag name
				Element parentTag = scriptTag.parent();
				gtmTagDTO.setGtmParentTag(parentTag.tagName());

				// verify that gtm tag immediately follows OneTrust tag
				Element oneTrustScriptTag = scriptTag.previousElementSibling();
				if (oneTrustScriptTag != null && oneTrustScriptTag.tagName().equalsIgnoreCase("script")
						&& oneTrustScriptTag.data().contains(ONE_TRUST_GTM_VALIDATE)) {
					gtmTagDTO.setGtmTagFollowsOTTag(Boolean.TRUE);

				} else {
					gtmTagDTO.setGtmTagFollowsOTTag(Boolean.FALSE);
				}
				gtmTags.add(gtmTagDTO);

			}
		}

		return gtmTags;
	}

	private static void enableSSLSocket() throws KeyManagementException, NoSuchAlgorithmException {
		HttpsURLConnection.setDefaultHostnameVerifier(new HostnameVerifier() {
			public boolean verify(String hostname, SSLSession session) {
				return true;
			}
		});
	}
}
