package com.cocacola.analytics.sitevalidator.utility;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cocacola.analytics.sitevalidator.dto.GTMTagDTO;
import com.cocacola.analytics.sitevalidator.dto.OneTrustTagDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Utility {

	public static String convertToDelimited(List<ValidateTagResponseDTO> validateTagResponseDTOs, String delimiter) {

		Map<String, Integer> maxOccurrences = getMaxOccurrences(validateTagResponseDTOs);
		Integer maxOneTrustTagOccurrence = (Integer) maxOccurrences.get("maxOneTrustTagOccurrence");
		Integer maxGTMTagOccurrence = (Integer) maxOccurrences.get("maxGTMTagOccurrence");

		StringBuilder header = createHeader(maxOneTrustTagOccurrence, maxGTMTagOccurrence, delimiter);
		StringBuilder body = createBody(validateTagResponseDTOs, maxOneTrustTagOccurrence, maxGTMTagOccurrence, delimiter);

		return header.append(body).toString();
	}
	
	public static String convertToJSON(List<ValidateTagResponseDTO> validateTagResponseDTOs) {
		ObjectMapper jsonMapper = new ObjectMapper();
		String json = null;
		try {
			json = jsonMapper.writeValueAsString(validateTagResponseDTOs);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		return json;
	}

	private static Map<String, Integer> getMaxOccurrences(List<ValidateTagResponseDTO> validateTagResponseDTOs) {

		Map<String, Integer> maxOccurrences = new HashMap<String, Integer>();
		int maxOneTrustTagOccurrence = 1;
		int maxGTMTagOccurrence = 1;

		for (ValidateTagResponseDTO validateTagResponseDTO : validateTagResponseDTOs) {

			maxOneTrustTagOccurrence = validateTagResponseDTO.getOneTrustTags().size() + 1 > maxOneTrustTagOccurrence
					? validateTagResponseDTO.getOneTrustTags().size()
					: maxOneTrustTagOccurrence;

			maxGTMTagOccurrence = validateTagResponseDTO.getGtmTags().size() + 1 > maxGTMTagOccurrence
					? validateTagResponseDTO.getGtmTags().size()
					: maxGTMTagOccurrence;

		}

		maxOccurrences.put("maxOneTrustTagOccurrence", maxOneTrustTagOccurrence);
		maxOccurrences.put("maxGTMTagOccurrence", maxGTMTagOccurrence);
		return maxOccurrences;

	}

	private static StringBuilder createHeader(Integer maxOneTrustTagOccurrence, Integer maxGTMTagOccurrence, String delimiter) {

		StringBuilder header = new StringBuilder();
		header.append("URL" + delimiter);
		header.append("Response Code" + delimiter);
		header.append("OT Tag Count" + delimiter);

		if (maxOneTrustTagOccurrence == 1) {
			header.append("OT Script" + delimiter);
			header.append("OT Source Type" + delimiter);
			header.append("OT Parent Tag" + delimiter);
		} else {
			for (int index = 1; index <= maxOneTrustTagOccurrence; index++) {
				header.append("OT Script " + index + delimiter);
				header.append("OT Source Type " + index + delimiter);
				header.append("OT Parent Tag " + index + delimiter);
			}
		}

		header.append("GTM Tag Count" + delimiter);

		if (maxGTMTagOccurrence == 1) {
			header.append("GTM ID" + delimiter);
			header.append("GTM Parent Tag" + delimiter);
			header.append("GTM Tag Follows OT Tag" + delimiter);
			header.append("GTM Anonymize IP" + delimiter);
		} else {
			for (int index = 1; index < maxGTMTagOccurrence + 1; index++) {
				header.append("GTM ID " + index + delimiter);
				header.append("GTM Parent Tag " + index + delimiter);
				header.append("GTM Tag Follows OT Tag " + index + delimiter);
				header.append("GTM Anonymize IP " + index + delimiter);
			}
		}

		header.deleteCharAt(header.length() - 1);
		header.append("\n");

		return header;
	}

	private static StringBuilder createBody(List<ValidateTagResponseDTO> validateTagResponseDTOs, Integer maxOneTrustTagOccurrence,
			Integer maxGTMTagOccurrence, String delimiter) {

		StringBuilder rows = new StringBuilder();

		for (ValidateTagResponseDTO validateTagResponseDTO : validateTagResponseDTOs) {
			rows.append(validateTagResponseDTO.getUrl());
			rows.append(delimiter);
			rows.append(validateTagResponseDTO.getResponseCode());
			rows.append(delimiter);
			rows.append(validateTagResponseDTO.getOneTrustTagCount());
			rows.append(delimiter);

			for (OneTrustTagDTO oneTrustTagDTO : validateTagResponseDTO.getOneTrustTags()) {
				rows.append(oneTrustTagDTO.getOtScript());
				rows.append(delimiter);
				rows.append(oneTrustTagDTO.getOtSourceType());
				rows.append(delimiter);
				rows.append(oneTrustTagDTO.getOtParentTag());
				rows.append(delimiter);
			}

			if (validateTagResponseDTO.getOneTrustTags().size() < maxOneTrustTagOccurrence) {
				int difference = maxOneTrustTagOccurrence - validateTagResponseDTO.getOneTrustTags().size();
				rows.append(delimiter.repeat(3 * difference));
			}

			rows.append(validateTagResponseDTO.getGtmTagCount());
			rows.append(delimiter);

			for (GTMTagDTO gtmTagDTO : validateTagResponseDTO.getGtmTags()) {
				rows.append(gtmTagDTO.getGtmId());
				rows.append(delimiter);
				rows.append(gtmTagDTO.getGtmParentTag());
				rows.append(delimiter);
				rows.append(gtmTagDTO.getGtmTagFollowsOTTag());
				rows.append(delimiter);
				rows.append(gtmTagDTO.getAnonymizeIP());
				rows.append(delimiter);
			}

			if (validateTagResponseDTO.getGtmTags().size() < maxGTMTagOccurrence) {
				int difference = maxGTMTagOccurrence - validateTagResponseDTO.getGtmTags().size();
				rows.append(delimiter.repeat(4 * difference));
			}

			rows.append("\n");

		}

		return rows;
	}

}
