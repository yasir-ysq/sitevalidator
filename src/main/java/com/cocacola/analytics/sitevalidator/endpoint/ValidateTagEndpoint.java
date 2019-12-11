package com.cocacola.analytics.sitevalidator.endpoint;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;

import com.cocacola.analytics.sitevalidator.dto.ValidateTagRequestDTO;
import com.cocacola.analytics.sitevalidator.service.ValidateTagService;

@Path("/validatetag")
public class ValidateTagEndpoint {

	@Inject
	private ValidateTagService validateTagService;

	@GET
	@Path("/ping")
	public Response ping() {
		return Response.ok().entity("Ping Endpoint is online").build();
	}

	@GET
	@Path("/input-string")
	public Response validateTagsFromInputString(final @QueryParam("siteURLs") String siteURLs,
			final @QueryParam("siteURLDelimiter") String siteURLDelimiter,
			final @QueryParam("responseFormat") String responseFormat) {
		
		validateTagService.

		return Response.ok().entity("Export Endpoint is online").build();
	}

	@POST
	@Path("/input-file")
	public Response validateTagsFromInputString(ValidateTagRequestDTO validateTagRequestDTO) {
		return Response.ok().entity("Export Endpoint is online").build();
	}

	@GET
	@Path("/export")
	public Response exportGet(ValidateTagRequestDTO validateTagRequestDTO) {
		return Response.ok().entity("Export Endpoint is online").build();
	}

}
