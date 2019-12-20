package com.cocacola.analytics.sitevalidator.service;

import java.util.List;

import com.cocacola.analytics.sitevalidator.dto.ValidateTagRequestDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;

public interface ValidateTagService {

	public List<ValidateTagResponseDTO> validateTagsFromInputString(final ValidateTagRequestDTO validateTagRequestDTO);

}
