package com.cocacola.analytics.sitevalidator;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cocacola.analytics.sitevalidator.dto.ValidateTagRequestDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;
import com.cocacola.analytics.sitevalidator.service.ValidateTagServiceImpl;
import com.cocacola.analytics.sitevalidator.utility.Utility;

public class SiteValidator {

	private static final String JSON = "json";
	private static final String DELIMITED = "delimited";
	private static Logger LOGGER = LoggerFactory.getLogger(SiteValidator.class);

	/**
	 * Command format: java -jar SiteValidator <input file path> <output file path>
	 * <response format> <response format>
	 * 
	 * @param args
	 */
	public static void main(String[] args) {

		String inputFilePath = args[0];
		String outputFilePath = args[1];
		String responseFormat = args[2];
		String delimiter = null;
		String singleURLCrawlTimeout = null;
		
		if (DELIMITED.equalsIgnoreCase(responseFormat)) {
			delimiter = args.length >= 4 ? args[3] : null;
			singleURLCrawlTimeout = args.length >= 5 ? args[4] : "0";
		}else if(JSON.equalsIgnoreCase(responseFormat)) {
			singleURLCrawlTimeout = args.length >= 4 ? args[3] : "0";
		}
		
		String error = "Usage: "
				+ "java -jar sitevalidator <input file path> <output file path> <response format> <optional - delimiter (*required when response format is delimited> <optional - site crawl timeout in seconds> \n"
				+ " Example 1: java -jar sitevalidator c:\\input\\siteurls.txt  c:\\output\\export.csv  delimited , \n"
				+ " Example 2: java -jar sitevalidator c:\\input\\siteurls.txt  c:\\output\\export.json json ";

		if (args == null || args.length == 0) {
			LOGGER.error(error);
			System.exit(-1);
		}

		if (inputFilePath == null || outputFilePath == null || (responseFormat == null)
				|| (responseFormat != null && !(JSON.equalsIgnoreCase(responseFormat) || DELIMITED.equalsIgnoreCase(responseFormat)))) {
			LOGGER.error(error);
			System.exit(-1);
		}

		if (responseFormat != null && DELIMITED.equalsIgnoreCase(responseFormat) && delimiter == null) {
			LOGGER.error(error);
			System.exit(-1);
		}

		int timeout = 0;
		try {
			timeout = Integer.parseInt(singleURLCrawlTimeout);
		} catch (NumberFormatException nfe) {
			LOGGER.error("Site timeout must be a number between 1 - 20");
			LOGGER.error(error);
			System.exit(-1);
		}

		Path file = Paths.get(inputFilePath);
		List<String> urls = new ArrayList<String>();
		BufferedReader reader = null;
		try {
			reader = Files.newBufferedReader(file);
			String siteURL = null;
			while ((siteURL = reader.readLine()) != null) {
				urls.add(siteURL);
			}
		} catch (IOException e) {
			LOGGER.error("Error occurred " + e.toString());
			System.exit(-1);
		} finally {
			try {
				reader.close();
			} catch (IOException e) {
				LOGGER.error("Error occurred: " + e.toString());
				System.exit(-1);
			}
		}

		ValidateTagRequestDTO validateTagRequestDTO = new ValidateTagRequestDTO();
		validateTagRequestDTO.setUrls(urls);
		validateTagRequestDTO.setResponseFormat(responseFormat);
		validateTagRequestDTO.setUrlDelimiter(delimiter);
		validateTagRequestDTO.setSingleURLCrawlTimeout(timeout);

		List<ValidateTagResponseDTO> validateTagResponseDTOs = new ValidateTagServiceImpl().validateTagsFromInputString(validateTagRequestDTO);
		String output = null;
		if (DELIMITED.equalsIgnoreCase(responseFormat)) {
			output = Utility.convertToDelimited(validateTagResponseDTOs, delimiter);
		} else if (JSON.equalsIgnoreCase(responseFormat)) {
			output = Utility.convertToJSON(validateTagResponseDTOs);
		}
		writeToFile(output, outputFilePath);
	}

	private static void writeToFile(final String output, final String outputFilePath) {
		try {
			String filePath = String.format(outputFilePath);
			System.out.println("Success - Export file created: " + filePath);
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
