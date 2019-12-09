package com.cocacola.analytics.sitevalidator.endpoint;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;

@Path("/validatetag")
public class ValidateTagEndpoint {

	@GET
	@Path("/ping")
	public Response ping() {
		return Response.ok().entity("Export Endpoint is online").build();
	}

	@GET
	@Path("/export")
	public Response export() {
		return Response.ok().entity("Export Endpoint is online").build();
	}
}
