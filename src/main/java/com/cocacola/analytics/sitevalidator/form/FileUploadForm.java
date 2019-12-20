package com.cocacola.analytics.sitevalidator.form;

import javax.ws.rs.DefaultValue;
import javax.ws.rs.FormParam;
import javax.ws.rs.core.MediaType;

import org.jboss.resteasy.annotations.providers.multipart.PartType;

public class FileUploadForm {

	public FileUploadForm() {
	}

	@FormParam("file")
	@PartType(MediaType.APPLICATION_OCTET_STREAM)
	private byte[] fileData;
	@FormParam("responseFormat")
	private String responseFormat;
	@FormParam("downloadFile")
	private Boolean downloadFile;
	@FormParam("delimeter")
	private String delimeter;
	@FormParam("singleURLCrawlTimeout")
	private Integer singleURLCrawlTimeout;

	public byte[] getFileData() {
		return fileData;
	}

	public void setFileData(byte[] fileData) {
		this.fileData = fileData;
	}

	public String getResponseFormat() {
		return responseFormat;
	}

	public void setResponseFormat(String responseFormat) {
		this.responseFormat = responseFormat;
	}

	public Boolean getDownloadFile() {
		return downloadFile;
	}

	public void setDownloadFile(Boolean downloadFile) {
		this.downloadFile = downloadFile;
	}

	public String getDelimeter() {
		return delimeter;
	}

	public void setDelimeter(String delimeter) {
		this.delimeter = delimeter;
	}

	public Integer getSingleURLCrawlTimeout() {
		return singleURLCrawlTimeout;
	}

	public void setSingleURLCrawlTimeout(Integer singleURLCrawlTimeout) {
		this.singleURLCrawlTimeout = singleURLCrawlTimeout;
	}
}
