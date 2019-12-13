package com.cocacola.analytics.sitevalidator.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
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

import com.cocacola.analytics.sitevalidator.dto.GTMTagDTO;
import com.cocacola.analytics.sitevalidator.dto.OneTrustTagDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagRequestDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;
import com.cocacola.analytics.sitevalidator.enums.HttpResponseStatusCode;

@Stateless
public class ValidateTagServiceImpl implements ValidateTagService {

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
//		validateTagRequestDTO.setUrls(Arrays.asList(validateTagRequestDTO.getRawURLs().split(validateTagRequestDTO.getUrlDelimiter())));
		validateTagRequestDTO.setUrls(Arrays.asList(Arrays.stream(validateTagRequestDTO.getRawURLs().split(",")).map(String::trim).toArray(String[]::new)));
		List<ValidateTagResponseDTO> response = validateTags(validateTagRequestDTO);
		return response;
	}

	public File validateTagsFromFile(final ValidateTagRequestDTO validateTagRequestDTO) {
		List<ValidateTagResponseDTO> response = validateTags(validateTagRequestDTO);
		return null;
	}

	private List<ValidateTagResponseDTO> validateTags(ValidateTagRequestDTO validateTagRequestDTO) {

		Instant start = Instant.now();
		System.out.println("Crawler started....");
		List<ValidateTagResponseDTO> validateTagResponseDTOs = new ArrayList<ValidateTagResponseDTO>();

		try {
			enableSSLSocket();
			for (String siteURL : validateTagRequestDTO.getUrls()) {
				ValidateTagResponseDTO validateTagResponseDTO = crawlURL(siteURL);
				// If site not found try different options
				if (validateTagResponseDTO.getResponseCode().equals(HttpResponseStatusCode.URL_NOT_ACTIVE.getResponseCode())) {
					validateTagResponseDTO = tryAlternateURLs(siteURL);
				}
				validateTagResponseDTOs.add(validateTagResponseDTO);
			}
		} catch (Exception x) {
			System.out.println("Exception: " + x.getCause());
		}

		Instant finish = Instant.now();
		float timeElapsed = (Duration.between(start, finish).toMillis()) / 1000 / 60;
		System.out.println("Crawler finished....Took time (minutes) : " + timeElapsed);

		return validateTagResponseDTOs;

	}

	private static ValidateTagResponseDTO tryAlternateURLs(String siteURL) throws IOException {

		ValidateTagResponseDTO validateTagResponseDTO = new ValidateTagResponseDTO();
		String url = null;
		if (siteURL.startsWith("https://")) {
			// try http
			validateTagResponseDTO = crawlURL(siteURL.replace("https://", "http://"));
			// if http also fails then try removing or adding www
			if (validateTagResponseDTO.getResponseCode().equals(HttpResponseStatusCode.URL_NOT_ACTIVE.getResponseCode())) {
				validateTagResponseDTO = siteURL.contains("://www.") ? crawlURL(url = siteURL.replace("://www.", "://"))
						: crawlURL(url = siteURL.replace("://", "://www."));
			}
		} else if (siteURL.startsWith("http://")) {
			// try https
			validateTagResponseDTO = crawlURL(siteURL.replace("http://", "https://"));
			// if https also fails then try removing or adding www
			if (validateTagResponseDTO.getResponseCode().equals(HttpResponseStatusCode.URL_NOT_ACTIVE.getResponseCode())) {
				validateTagResponseDTO = siteURL.contains("://www.") ? crawlURL(url = siteURL.replace("://www.", "://"))
						: crawlURL(url = siteURL.replace("://", "://www."));
			}
		}

		validateTagResponseDTO.setURL(url);
		return validateTagResponseDTO;
	}

	private static ValidateTagResponseDTO crawlURL(String siteURL) throws IOException {

		ValidateTagResponseDTO validateTagResponseDTO = new ValidateTagResponseDTO();
		validateTagResponseDTO.setURL(siteURL);
		Integer responseCode = null;

		try {
			Response response = Jsoup.connect(siteURL).followRedirects(true).ignoreHttpErrors(true).execute();
			responseCode = response.statusCode();
		} catch (HttpStatusException x) {
			responseCode = HttpResponseStatusCode.HTTP_NOT_FOUND.getResponseCode();
		} catch (UnknownHostException x) {
			responseCode = HttpResponseStatusCode.URL_NOT_ACTIVE.getResponseCode();
		} catch (SSLHandshakeException x) {
			responseCode = HttpResponseStatusCode.CERTIFICATE_NOT_VALID.getResponseCode();
		} catch (Exception x) {
			responseCode = HttpResponseStatusCode.ERROR.getResponseCode();
			// responseCode = siteURL + ", Error: " + x.getMessage();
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
		}

		return validateTagResponseDTO;

	}

	static List<OneTrustTagDTO> validateOneTrustTag(final Document dom,
			final ValidateTagResponseDTO validateTagResponseDTO) {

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
				}else {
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

	private static void writeToFile(final String output) {
		try {
			String pattern = "MM-dd-yyyy_HH-mm-ss";
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
			String timestamp = simpleDateFormat.format(new Date());
			String filePath = String.format(OUTPUT_FILE_PATH, timestamp);

			System.out.println("Writing to a file: " + filePath);
			File export = new File(filePath);
			export.createNewFile();

			FileOutputStream fileOutputStream = new FileOutputStream(export);
			fileOutputStream.write(output.getBytes());
			fileOutputStream.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

}
