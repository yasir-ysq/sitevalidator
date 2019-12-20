package com.cocacola.analytics.sitevalidator.endpoint;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;

import javax.ejb.EJB;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Application;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;

import org.jboss.resteasy.annotations.providers.multipart.MultipartForm;
import org.jboss.resteasy.spi.ApplicationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cocacola.analytics.sitevalidator.dto.ValidateTagRequestDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;
import com.cocacola.analytics.sitevalidator.form.FileUploadForm;
import com.cocacola.analytics.sitevalidator.service.ValidateTagService;
import com.cocacola.analytics.sitevalidator.utility.Utility;

@Path("/validatetag")
@Produces(MediaType.APPLICATION_JSON)
public class ValidateTagEndpoint {

	private static Logger LOGGER = LoggerFactory.getLogger(ValidateTagEndpoint.class);
	@EJB
	private ValidateTagService validateTagService;

	@GET
	@Path("/ping")
	public Response ping() {
		return Response.ok().entity("Ping Endpoint is online").build();
	}

	@GET
	public Response validateTags(final @NotNull @QueryParam("urls") String urls, final @NotNull @QueryParam("delimiter") String delimiter,
			final @NotNull @QueryParam("responseFormat") String responseFormat) {

		ValidateTagRequestDTO validateTagRequestDTO = new ValidateTagRequestDTO();
		validateTagRequestDTO.setRawURLs(urls);
		validateTagRequestDTO.setUrlDelimiter(delimiter);
		validateTagRequestDTO.setResponseFormat(responseFormat);

		List<ValidateTagResponseDTO> validateTagResponseDTOs = validateTagService.validateTagsFromInputString(validateTagRequestDTO);

		return Response.ok().entity(validateTagResponseDTOs).build();
	}

	@POST
	public Response validateTags(ValidateTagRequestDTO validateTagRequestDTO) {
		List<ValidateTagResponseDTO> validateTagResponseDTOs = validateTagService.validateTagsFromInputString(validateTagRequestDTO);
		return Response.ok().entity(validateTagResponseDTOs).build();
	}

	@POST
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	@Path("/file")
	public Response validateTagsFromFile(@MultipartForm FileUploadForm form) {

		String filePath = createFile(form);
		List<String> urls = readFile(filePath);

		ValidateTagRequestDTO validateTagRequestDTO = new ValidateTagRequestDTO();
		validateTagRequestDTO.setUrls(urls);
		validateTagRequestDTO.setSingleURLCrawlTimeout(form.getSingleURLCrawlTimeout());
		
		List<ValidateTagResponseDTO> validateTagResponseDTOs = validateTagService.validateTagsFromInputString(validateTagRequestDTO);
		
		if (form.getDownloadFile()!=null && form.getDownloadFile()) {

			ResponseBuilder responseBuilder = null;
			// convert response into delimited file
			if(form.getResponseFormat() != null && "delimited".equals(form.getResponseFormat())) {
				validateTagRequestDTO.setResponseFormat(form.getResponseFormat());
				validateTagRequestDTO.setUrlDelimiter(form.getDelimeter());
				String output = Utility.convertToDelimited(validateTagResponseDTOs, form.getDelimeter());
				responseBuilder = Response.ok(output);
				responseBuilder.header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=\"export.csv\"");
			}else {
				responseBuilder = Response.ok(validateTagResponseDTOs);
				responseBuilder.header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=\"export.json\"");
			}
			
			return responseBuilder.build();
		}
		
		return Response.ok().entity(validateTagResponseDTOs).build();
	}

	private String createFile(FileUploadForm form) {
		String INPUT_FILE_PATH = "sites_%s.txt";
		String pattern = "MM-dd-yyyy_HH-mm-ss";
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
		String timestamp = simpleDateFormat.format(new Date());
		String filePath = String.format(INPUT_FILE_PATH, timestamp);
		try {
			// Save the file
			File file = new File(filePath);
			if (!file.exists()) {
				file.createNewFile();
			}
			FileOutputStream fos = new FileOutputStream(file);
			fos.write(form.getFileData());
			fos.flush();
			fos.close();
		} catch (IOException e) {
			LOGGER.error("Message: " + e.getMessage() + " Cause: " + e.getCause());
			throw new ApplicationException(e);
		}
		return filePath;
	}

	private List<String> readFile(final String filePath) {

		List<String> urls = new ArrayList<String>();
		File file = new File(filePath);
		try (Stream<String> linesStream = Files.lines(file.toPath())) {
			linesStream.forEach(line -> {
				urls.add(line);
			});
		} catch (IOException e) {
			LOGGER.error("Message: " + e.getMessage() + " Cause: " + e.getCause());
			throw new ApplicationException(e);
		}
		return urls;
	}

}
