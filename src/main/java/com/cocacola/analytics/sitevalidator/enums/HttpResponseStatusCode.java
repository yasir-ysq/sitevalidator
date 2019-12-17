package com.cocacola.analytics.sitevalidator.enums;

import java.net.HttpURLConnection;

public enum HttpResponseStatusCode {

	HTTP_OK(HttpURLConnection.HTTP_OK, "200-OK"), HTTP_NOT_FOUND(HttpURLConnection.HTTP_NOT_FOUND, "404-Not Found"),
	URL_NOT_ACTIVE(100, "100-URL Not Active"), CERTIFICATE_NOT_VALID(101, "101-Certificate is not correct. SSLHandshakeError"), ERROR(102, "102");

	private Integer responseCode;
	private String description;

	HttpResponseStatusCode(final Integer responseCode, String description) {
		this.responseCode = responseCode;
		this.description = description;
	}

	public Integer getResponseCode() {
		return responseCode;
	}

	public void setResponseCode(Integer responseCode) {
		this.responseCode = responseCode;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

}
