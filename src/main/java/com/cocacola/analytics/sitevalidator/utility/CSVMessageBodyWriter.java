package com.cocacola.analytics.sitevalidator.utility;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.List;

import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.MessageBodyWriter;
import javax.ws.rs.ext.Provider;

import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;

@Provider
@Produces("text/csv")
public class CSVMessageBodyWriter implements MessageBodyWriter {

	@Override
	public boolean isWriteable(Class type, Type genericType, Annotation[] annotations, MediaType mediaType) {
		return List.class.isAssignableFrom(type);
	}

	@Override
	public void writeTo(Object object, Class type, Type genericType, Annotation[] annotations, MediaType mediaType,
			MultivaluedMap httpHeaders, OutputStream entityStream) throws IOException, WebApplicationException {

		List<ValidateTagResponseDTO> data = (List<ValidateTagResponseDTO>) object;

		if (data != null && data.size() > 0) {
			CsvMapper mapper = new CsvMapper();
			Object o = data.get(0);
			CsvSchema schema = CsvSchema.builder().addColumn("url").addColumn("responseCode").addColumn("oneTrustTagCount")
					.addArrayColumn("oneTrustTags", ",").addColumn("gtmTagCount").addArrayColumn("gtmTags", ",").build().withHeader();

			mapper.writer(schema).writeValue(entityStream, data);
		}

	}

}
