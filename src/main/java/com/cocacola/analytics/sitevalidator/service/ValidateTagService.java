package com.cocacola.analytics.sitevalidator.service;

import java.io.File;
import java.util.List;

import com.cocacola.analytics.sitevalidator.dto.ValidateTagRequestDTO;
import com.cocacola.analytics.sitevalidator.dto.ValidateTagResponseDTO;

public interface ValidateTagService {
	
	public List<ValidateTagResponseDTO> validateTagsFromInputString(final ValidateTagRequestDTO validateTagRequestDTO);
	public File validateTagsFromFile(final ValidateTagRequestDTO validateTagRequestDTO);
	
}
