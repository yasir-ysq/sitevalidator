package com.cocacola.analytics.sitevalidator.form;

import javax.ws.rs.FormParam;
import javax.ws.rs.core.MediaType;

import org.jboss.resteasy.annotations.providers.multipart.PartType;

public class FileUploadForm {
	
	public FileUploadForm() {
    }
 
    private byte[] fileData;
    private String responseFormat;
 
    public byte[] getFileData() {
        return fileData;
    }
 
    @FormParam("file")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
    }
	

}
