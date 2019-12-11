package com.cocacola.analytics.sitevalidator.dto;

public class GTMTagDTO {

	private String gtmTagPresent;
	private String gtmId;
	private String gtmParentTag;
	private String gtmTagFollowsOTTag;

	public String getGtmTagPresent() {
		return gtmTagPresent;
	}

	public void setGtmTagPresent(String gtmTagPresent) {
		this.gtmTagPresent = gtmTagPresent;
	}

	public String getGtmId() {
		return gtmId;
	}

	public void setGtmId(String gtmId) {
		this.gtmId = gtmId;
	}

	public String getGtmParentTag() {
		return gtmParentTag;
	}

	public void setGtmParentTag(String gtmParentTag) {
		this.gtmParentTag = gtmParentTag;
	}

	public String getGtmTagFollowsOTTag() {
		return gtmTagFollowsOTTag;
	}

	public void setGtmTagFollowsOTTag(String gtmTagFollowsOTTag) {
		this.gtmTagFollowsOTTag = gtmTagFollowsOTTag;
	}

}
