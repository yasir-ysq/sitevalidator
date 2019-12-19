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

	private static Logger LOGGER = LoggerFactory.getLogger(SiteValidator.class);

	/**
	 * Command format: java -jar SiteValidator <input file path> <output file path>
	 * <response format> <response format>
	 * 
	 * @param args
	 */
	public static void main(String[] args) {

		String error = "Usage: " + "java -jar sitevalidator <input file path> <output file path> <response format> \n"
				+ " Example 1: java -jar sitevalidator c:\\input\\siteurls.txt  c:\\output\\export.csv  csv \n"
				+ " Example 2: java -jar sitevalidator c:\\input\\siteurls.txt  c:\\output\\export.json json ";

		if (args == null || args.length == 0) {
			LOGGER.error(error);
		}

		String inputFilePath = args[0];
		String outputFilePath = args[1];
		String responseFormat = args[2];

		if (inputFilePath == null || outputFilePath == null || (responseFormat == null)
				|| (responseFormat != null && !("json".equals(responseFormat) || "csv".equals(responseFormat)))) {
			LOGGER.error(error);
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
			}
		}

		ValidateTagRequestDTO validateTagRequestDTO = new ValidateTagRequestDTO();
		validateTagRequestDTO.setUrls(urls);
		validateTagRequestDTO.setResponseFormat(responseFormat);
		List<ValidateTagResponseDTO> validateTagResponseDTOs = new ValidateTagServiceImpl()
				.validateTagsFromInputString(validateTagRequestDTO);
		String csv = Utility.convertToCSV(validateTagResponseDTOs);
		writeToFile(csv, outputFilePath);

	}

	private static void writeToFile(final String output, final String outputFilePath) {
		try {
			String filePath = String.format(outputFilePath);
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
