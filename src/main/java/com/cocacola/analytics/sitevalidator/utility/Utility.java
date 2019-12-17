package com.cocacola.analytics.sitevalidator.utility;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cocacola.analytics.sitevalidator.dto.GTMTagDTO;
import com.cocacola.analytics.sitevalidator.dto.OneTrustTagDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;

public class Utility {

	public static String convertToCSV(List<ValidateTagResponseDTO> validateTagResponseDTOs) {

		Map<String, Integer> maxOccurrences = getMaxOccurrences(validateTagResponseDTOs);
		Integer maxOneTrustTagOccurrence = (Integer) maxOccurrences.get("maxOneTrustTagOccurrence");
		Integer maxGTMTagOccurrence = (Integer) maxOccurrences.get("maxGTMTagOccurrence");

		StringBuilder header = createHeader(maxOneTrustTagOccurrence, maxGTMTagOccurrence);
		StringBuilder body = createBody(validateTagResponseDTOs, maxOneTrustTagOccurrence, maxGTMTagOccurrence);

		return header.append(body).toString();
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

	private static StringBuilder createHeader(Integer maxOneTrustTagOccurrence, Integer maxGTMTagOccurrence) {

		StringBuilder header = new StringBuilder();
		header.append("URL,");
		header.append("Response Code,");
		header.append("OT Tag Count,");

		if (maxOneTrustTagOccurrence == 1) {
			header.append("OT Script,");
			header.append("OT Source Type,");
			header.append("OT Parent Tag,");
		} else {
			for (int index = 1; index <= maxOneTrustTagOccurrence; index++) {
				header.append("OT Script " + index + ",");
				header.append("OT Source Type " + index + ",");
				header.append("OT Parent Tag " + index + ",");
			}
		}

		header.append("GTM Tag Count,");

		if (maxGTMTagOccurrence == 1) {
			header.append("GTM ID,");
			header.append("GTM Parent Tag,");
			header.append("GTM Tag Follows OT Tag,");
			header.append("GTM Anonymize IP,");
		} else {
			for (int index = 1; index < maxGTMTagOccurrence + 1; index++) {
				header.append("GTM ID " + index + ",");
				header.append("GTM Parent Tag " + index + ",");
				header.append("GTM Tag Follows OT Tag " + index + ",");
				header.append("GTM Anonymize IP " + index + ",");
			}
		}

		header.deleteCharAt(header.length() - 1);
		header.append("\n");

		return header;
	}

	private static StringBuilder createBody(List<ValidateTagResponseDTO> validateTagResponseDTOs, Integer maxOneTrustTagOccurrence,
			Integer maxGTMTagOccurrence) {

		StringBuilder rows = new StringBuilder();

		for (ValidateTagResponseDTO validateTagResponseDTO : validateTagResponseDTOs) {
			rows.append(validateTagResponseDTO.getUrl());
			rows.append(",");
			rows.append(validateTagResponseDTO.getResponseCode());
			rows.append(",");
			rows.append(validateTagResponseDTO.getOneTrustTagCount());
			rows.append(",");

			for (OneTrustTagDTO oneTrustTagDTO : validateTagResponseDTO.getOneTrustTags()) {
				rows.append(oneTrustTagDTO.getOtScript());
				rows.append(",");
				rows.append(oneTrustTagDTO.getOtSourceType());
				rows.append(",");
				rows.append(oneTrustTagDTO.getOtParentTag());
				rows.append(",");
			}

			if (validateTagResponseDTO.getOneTrustTags().size() < maxOneTrustTagOccurrence) {
				int difference = maxOneTrustTagOccurrence - validateTagResponseDTO.getOneTrustTags().size();
				rows.append(",".repeat(3 * difference));
			}

			rows.append(validateTagResponseDTO.getGtmTagCount());
			rows.append(",");

			for (GTMTagDTO gtmTagDTO : validateTagResponseDTO.getGtmTags()) {
				rows.append(gtmTagDTO.getGtmId());
				rows.append(",");
				rows.append(gtmTagDTO.getGtmParentTag());
				rows.append(",");
				rows.append(gtmTagDTO.getGtmTagFollowsOTTag());
				rows.append(",");
				rows.append(gtmTagDTO.getAnonymizeIP());
				rows.append(",");
			}

			if (validateTagResponseDTO.getGtmTags().size() < maxGTMTagOccurrence) {
				int difference = maxGTMTagOccurrence - validateTagResponseDTO.getGtmTags().size();
				rows.append(",".repeat(4 * difference));
			}

			rows.append("\n");

		}

		return rows;
	}

}
