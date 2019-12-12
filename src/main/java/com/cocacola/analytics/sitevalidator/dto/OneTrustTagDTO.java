package com.cocacola.analytics.sitevalidator.dto;

import java.io.Serializable;

public class OneTrustTagDTO implements Serializable {
	
	private static final long serialVersionUID = -5393314135603950637L;
	private String otScript;
	private String otSourceType;
	private String otParentTag;

	public String getOtScript() {
		return otScript;
	}

	public void setOtScript(String otScript) {
		this.otScript = otScript;
	}

	public String getOtSourceType() {
		return otSourceType;
	}

	public void setOtSourceType(String otSourceType) {
		this.otSourceType = otSourceType;
	}

	public String getOtParentTag() {
		return otParentTag;
	}

	public void setOtParentTag(String otParentTag) {
		this.otParentTag = otParentTag;
	}

}
