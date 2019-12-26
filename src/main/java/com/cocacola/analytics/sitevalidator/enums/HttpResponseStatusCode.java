package com.cocacola.analytics.sitevalidator.enums;

import java.net.HttpURLConnection;

public enum HttpResponseStatusCode {

	HTTP_OK(HttpURLConnection.HTTP_OK, "200-OK"), HTTP_NOT_FOUND(HttpURLConnection.HTTP_NOT_FOUND, "404-Not Found"),
	URL_NOT_ACTIVE(105, "105-Name not resolved / URL Not Active"), CERTIFICATE_NOT_VALID(106, "106-SSL Handshake Error / Certificate is not correct"),
	TIMEOUT(408, "408-Request timeout");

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
