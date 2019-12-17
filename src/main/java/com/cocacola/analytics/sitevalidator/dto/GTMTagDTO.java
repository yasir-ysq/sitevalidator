package com.cocacola.analytics.sitevalidator.dto;

import java.io.Serializable;

public class GTMTagDTO implements Serializable {

	private static final long serialVersionUID = -1473783875643304081L;
	private String gtmId;
	private String gtmParentTag;
	private Boolean gtmTagFollowsOTTag;
	private Boolean anonymizeIP;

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

	public Boolean getGtmTagFollowsOTTag() {
		return gtmTagFollowsOTTag;
	}

	public void setGtmTagFollowsOTTag(Boolean gtmTagFollowsOTTag) {
		this.gtmTagFollowsOTTag = gtmTagFollowsOTTag;
	}

	public Boolean getAnonymizeIP() {
		return anonymizeIP;
	}

	public void setAnonymizeIP(Boolean anonymizeIP) {
		this.anonymizeIP = anonymizeIP;
	}

	
}
