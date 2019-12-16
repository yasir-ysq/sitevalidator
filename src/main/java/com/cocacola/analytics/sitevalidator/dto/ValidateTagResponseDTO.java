package com.cocacola.analytics.sitevalidator.dto;

import java.util.List;

public class ValidateTagResponseDTO {

	private String url;
	private Integer responseCode;
	private Integer oneTrustTagCount;
	private List<OneTrustTagDTO> oneTrustTags;
	private Integer gtmTagCount;
	private List<GTMTagDTO> gtmTags;

	public String getUrl() {
		return url;
	}

	public void setUrl(String uRL) {
		url = uRL;
	}

	public Integer getResponseCode() {
		return responseCode;
	}

	public void setResponseCode(Integer responseCode) {
		this.responseCode = responseCode;
	}

	public Integer getOneTrustTagCount() {
		return oneTrustTagCount;
	}

	public void setOneTrustTagCount(Integer oneTrustTagCount) {
		this.oneTrustTagCount = oneTrustTagCount;
	}

	public List<OneTrustTagDTO> getOneTrustTags() {
		return oneTrustTags;
	}

	public void setOneTrustTags(List<OneTrustTagDTO> oneTrustTags) {
		this.oneTrustTags = oneTrustTags;
	}

	public Integer getGtmTagCount() {
		return gtmTagCount;
	}

	public void setGtmTagCount(Integer gtmTagCount) {
		this.gtmTagCount = gtmTagCount;
	}

	public List<GTMTagDTO> getGtmTags() {
		return gtmTags;
	}

	public void setGtmTags(List<GTMTagDTO> gtmTags) {
		this.gtmTags = gtmTags;
	}

}
