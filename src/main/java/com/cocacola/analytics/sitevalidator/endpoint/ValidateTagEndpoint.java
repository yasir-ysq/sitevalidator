package com.cocacola.analytics.sitevalidator.endpoint;

import java.util.List;

import javax.ejb.EJB;
import javax.validation.constraints.NotNull;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.cocacola.analytics.sitevalidator.dto.ValidateTagRequestDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;
import com.cocacola.analytics.sitevalidator.service.ValidateTagService;

@Path("/validatetag")
@Produces(MediaType.APPLICATION_JSON)
public class ValidateTagEndpoint {

	@EJB
	private ValidateTagService validateTagService;

	@GET
	@Path("/ping")
	public Response ping() {
		return Response.ok().entity("Ping Endpoint is online").build();
	}

	@GET
	public Response validateTags(final @NotNull @QueryParam("urls") String urls,
			final @NotNull @QueryParam("delimiter") String delimiter,
			final @NotNull @QueryParam("responseFormat") String responseFormat) {

		ValidateTagRequestDTO validateTagRequestDTO = new ValidateTagRequestDTO();
		validateTagRequestDTO.setRawURLs(urls);
		validateTagRequestDTO.setUrlDelimiter(delimiter);
		validateTagRequestDTO.setResponseFormat(responseFormat);

		List<ValidateTagResponseDTO> validateTagResponseDTOs = validateTagService
				.validateTagsFromInputString(validateTagRequestDTO);

		return Response.ok().entity(validateTagResponseDTOs).build();
	}

	@POST
	public Response validateTags(ValidateTagRequestDTO validateTagRequestDTO) {
		validateTagService.validateTagsFromInputString(validateTagRequestDTO);
		return Response.ok().entity("Export Endpoint is online").build();
	}

	@POST
	@Path("/file")
	public Response validateTagsFromFile(ValidateTagRequestDTO validateTagRequestDTO) {
		validateTagService.validateTagsFromInputString(null);
		return Response.ok().entity("Export Endpoint is online").build();
	}

}
