package com.cocacola.analytics.sitevalidator.dto;

import java.io.File;
import java.io.Serializable;
import java.util.List;

public class ValidateTagRequestDTO implements Serializable {

	private static final long serialVersionUID = 4113813931158243152L;
	private File urlFile;
	private String rawURLs;
	private String urlDelimiter;
	private List<String> urls;
	private String responseFormat;
	private Integer singleURLCrawlTimeout;

	public File getUrlFile() {
		return urlFile;
	}

	public void setUrlFile(File urlFile) {
		this.urlFile = urlFile;
	}

	public String getRawURLs() {
		return rawURLs;
	}

	public void setRawURLs(String rawURLs) {
		this.rawURLs = rawURLs;
	}

	public String getUrlDelimiter() {
		return urlDelimiter;
	}

	public void setUrlDelimiter(String urlDelimiter) {
		this.urlDelimiter = urlDelimiter;
	}

	public List<String> getUrls() {
		return urls;
	}

	public void setUrls(List<String> urls) {
		this.urls = urls;
	}

	public String getResponseFormat() {
		return responseFormat;
	}

	public void setResponseFormat(String responseFormat) {
		this.responseFormat = responseFormat;
	}

	public Integer getSingleURLCrawlTimeout() {
		return singleURLCrawlTimeout;
	}

	public void setSingleURLCrawlTimeout(Integer singleURLCrawlTimeout) {
		this.singleURLCrawlTimeout = singleURLCrawlTimeout;
	}
}
