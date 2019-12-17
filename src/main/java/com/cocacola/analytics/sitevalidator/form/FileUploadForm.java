package com.cocacola.analytics.sitevalidator.form;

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

}
