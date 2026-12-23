package com.fabricstore.FabricStore.web;

import com.fabricstore.FabricStore.service.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class ErrorAdvice {

	@ExceptionHandler(BusinessException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String business(BusinessException ex, Model model) {
		model.addAttribute("message", ex.getMessage());
		return "problem";
	}
}
