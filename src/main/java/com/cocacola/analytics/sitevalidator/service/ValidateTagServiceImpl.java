package com.cocacola.analytics.sitevalidator.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

import com.cocacola.analytics.sitevalidator.dto.ValidateTagRequestDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;

public class ValidateTagServiceImpl {

	static String INPUT_FILE_PATH = "src/main/resources/sites.txt";
	static String OUTPUT_FILE_PATH = "output/export_%s.csv";
	static String GTM_TAG_VALIDATE = "www.googletagmanager.com/gtm.js";
	static String GTM_REGEX = "GTM-\\w+";
	static String ONE_TRUST_CDN_VALIDATE = "https://cdn.cookielaw.org/consent";
	static String ONE_TRUST_NON_CDN_VALIDATE = "https://optanon.blob.core.windows.net/consent";
	static String ONE_TRUST_GTM_VALIDATE = "OneTrustGroupsUpdated";
	static String HEADER = "URL, Response Code, OT script, OT Source Type, OT parent tag, Duplictae OT script, Duplictae OT Source Type, Duplictae OT parent tag, GTM tag present, GMT ID, GTM parent tag, GTM tag follows OT tag, Duplicate GTM tag present, Duplicate GTM Tag Id, Duplicate GTM parent tag,GTM tag follows OT tag\n";

	// Response code
	static String URL_NOT_ACTIVE = "Error: URL not active. Please check URL";
	static String RESPONSE_CODE_404 = "HTTP response status code: 404";
	static String RESPONSE_CODE_200 = "HTTP response status code: 200";
	static String CERTIFICATE_NOT_VALID = "Error: Site certificate is not correct. SSLHandshakeError";

	public List<ValidateTagResponseDTO> validateTagsFromInputString(final ValidateTagRequestDTO validateTagRequestDTO) {
		List<ValidateTagResponseDTO> response = validateTags(validateTagRequestDTO);
		return response;
	}

	public List<ValidateTagResponseDTO> validateTagsFromInputFile(final ValidateTagRequestDTO validateTagRequestDTO) {
		List<ValidateTagResponseDTO> response = validateTags(validateTagRequestDTO);
		return response;
	}
	
	public List<ValidateTagResponseDTO> validateTags(ValidateTagRequestDTO validateTagRequestDTO) {
		
		Instant start = Instant.now();
		System.out.println("Crawler started....");
		Path file = Paths.get(INPUT_FILE_PATH);
		// Read site url from input file resources/sites.txt one by one and validate
		Charset charset = Charset.forName("US-ASCII");
		StringBuilder allSitesOutput = new StringBuilder(HEADER);

		try {
			enableSSLSocket();

			BufferedReader reader = Files.newBufferedReader(file, charset);
			String siteURL = null;
			while ((siteURL = reader.readLine()) != null) {
				String responseCode = crawlURL(siteURL);
//				System.out.println(siteOutput.toString());
				// If site not found try different options
				if (responseCode.contains(URL_NOT_ACTIVE)) {
					responseCode = tryAlternateURLs(siteURL);
				}
				allSitesOutput.append(responseCode);
			}
		} catch (Exception x) {
			System.out.println("Exception: " + x.getCause());
		}

		writeToFile(allSitesOutput.toString());
		Instant finish = Instant.now();
		float timeElapsed = (Duration.between(start, finish).toMillis()) / 1000 / 60;
		System.out.println("Crawler finished....Took time (minutes) : " + timeElapsed);
		
		return null;
		
	}
	
	private static String tryAlternateURLs(String siteURL) throws IOException {

		String responseCode = null;
		String url = null;
		if (siteURL.startsWith("https://")) {
			// try http
			responseCode = crawlURL(siteURL.replace("https://", "http://"));
			// if http also fails then try removing or adding www
			if (responseCode.contains(URL_NOT_ACTIVE)) {
				responseCode = siteURL.contains("://www.") ? crawlURL(url = siteURL.replace("://www.", "://"))
						: crawlURL(url = siteURL.replace("://", "://www."));
			}
		} else if (siteURL.startsWith("http://")) {
			// try https
			responseCode = crawlURL(siteURL.replace("http://", "https://"));
			// if https also fails then try removing or adding www
			if (responseCode.contains(URL_NOT_ACTIVE)) {
				responseCode = siteURL.contains("://www.") ? crawlURL(url = siteURL.replace("://www.", "://"))
						: crawlURL(url = siteURL.replace("://", "://www."));
			}
		}
		return responseCode.replace(url, siteURL);
	}

	private static String crawlURL(String siteURL) throws IOException {

		StringBuilder returnValue = new StringBuilder();
		String responseCode = null;

		try {
			Response response = Jsoup.connect(siteURL).followRedirects(true).ignoreHttpErrors(true).execute();
			responseCode = siteURL + ", HTTP response status code: " + response.statusCode();
		} catch (HttpStatusException x) {
			responseCode = siteURL + ", " + RESPONSE_CODE_404;
		} catch (UnknownHostException x) {
			responseCode = siteURL + ", " + URL_NOT_ACTIVE;
		} catch (SSLHandshakeException x) {
			responseCode = siteURL + ", " + CERTIFICATE_NOT_VALID;
		} catch (Exception x) {
			responseCode = siteURL + ", Error: " + x.getMessage();
		}

		returnValue.append(responseCode);

		// If response code is 200 then validate OT and GTM tags on site
		if (responseCode.contains(RESPONSE_CODE_200)) {
			Document dom = Jsoup.connect(siteURL).get();
			String oneTrustResponse = validateOneTrustTag(dom);
			returnValue.append(oneTrustResponse);
			String gtmResponse = validateGTMTag(dom);
			returnValue.append(gtmResponse);
		}

		returnValue.append("\n");
		return returnValue.toString();

	}

	static String validateOneTrustTag(final Document dom) {
		// OT script: URL/N/A, OT Source Type: CDN/Direct, OT parent tag: head
		StringBuilder returnValue = new StringBuilder();
		Elements tagsUsingCDN = dom.getElementsByAttributeValueStarting("src", ONE_TRUST_CDN_VALIDATE);
		for (Element tagUsingCDN : tagsUsingCDN) {
			returnValue.append(",");
			returnValue.append(tagUsingCDN.attr("src"));
			returnValue.append(",CDN,");
			Element parentOTTag = tagUsingCDN.parent();
			returnValue.append(parentOTTag.tagName());
		}

		Elements tagsNotUsingCDN = dom.getElementsByAttributeValueStarting("src", ONE_TRUST_NON_CDN_VALIDATE);
		for (Element tagNotUsingCDN : tagsNotUsingCDN) {
			returnValue.append(",");
			returnValue.append(tagNotUsingCDN.attr("src"));
			returnValue.append(",Direct,");
			Element parentOTTag = tagNotUsingCDN.parent();
			returnValue.append(parentOTTag.tagName());
		}

		// No OneTrust tag present on site
		if (tagsUsingCDN.size() == 0 && tagsNotUsingCDN.size() == 0) {
			returnValue.append(", N/A, N/A, N/A, N/A, N/A, N/A");
		}
		// One OT tage present, so we need to set N/A for duplicate OT tag
		else if (tagsUsingCDN.size() + tagsNotUsingCDN.size() == 1) {
			returnValue.append(", N/A, N/A, N/A");
		}

		return returnValue.toString();
	}

	static String validateGTMTag(final Document dom) {

		// GTM tag present: True/False, GTM ID: GTM-XXXXX, GTM parent tag: head, GTM tag
		// follows OT tag: True/False
		StringBuilder returnValue = new StringBuilder();
		boolean gtmTagFound = false;
		Elements allScriptTags = dom.getElementsByTag("script");
		for (Element scriptTag : allScriptTags) {
			if (scriptTag.data().contains(GTM_TAG_VALIDATE)) {
				gtmTagFound = true;
				returnValue.append(", True");
				Pattern pattern = Pattern.compile(GTM_REGEX);
				Matcher matcher = pattern.matcher(scriptTag.data());
				if (matcher.find()) {
					returnValue.append(", " + matcher.group());
				}

				// Parent tag name
				Element parentTag = scriptTag.parent();
				returnValue.append(",");
				returnValue.append(parentTag.tagName());

				// verify that gtm tag immediately follows OneTrust tag
				Element oneTrustScriptTag = scriptTag.previousElementSibling();
				if (oneTrustScriptTag != null && oneTrustScriptTag.tagName().equalsIgnoreCase("script")
						&& oneTrustScriptTag.data().contains(ONE_TRUST_GTM_VALIDATE)) {
					returnValue.append(", True");
				} else {
					returnValue.append(", False");
				}

			}
		}

		if (!gtmTagFound) {
			returnValue.append(", False, N/A, N/A");
		}

		return returnValue.toString();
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
