package com.cocacola.analytics.sitevalidator.dto;

import java.io.File;

public class ValidateTagRequestDTO {

	private File siteURLFile;
	private String siteURLs;
	private String siteURLDelimiter;
	private String responseFormat;

	public File getSiteURLFile() {
		return siteURLFile;
	}

	public void setSiteURLFile(File siteURLFile) {
		this.siteURLFile = siteURLFile;
	}

	public String getSiteURLs() {
		return siteURLs;
	}

	public void setSiteURLs(String siteURLs) {
		this.siteURLs = siteURLs;
	}

	public String getSiteURLDelimiter() {
		return siteURLDelimiter;
	}

	public void setSiteURLDelimiter(String siteURLDelimiter) {
		this.siteURLDelimiter = siteURLDelimiter;
	}

	public String getResponseFormat() {
		return responseFormat;
	}

	public void setResponseFormat(String responseFormat) {
		this.responseFormat = responseFormat;
	}
}
