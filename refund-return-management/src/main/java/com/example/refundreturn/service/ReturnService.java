package com.example.refundreturn.service;

import com.example.refundreturn.dto.CreateReturnRequestDto;
import com.example.refundreturn.dto.InitiateRefundDto;
import com.example.refundreturn.dto.ReturnResponseDto;
import com.example.refundreturn.enums.ReturnStatus;

import java.util.List;

public interface ReturnService {

    ReturnResponseDto createReturnRequest(CreateReturnRequestDto dto);

    ReturnResponseDto getReturnRequest(Long id);

    List<ReturnResponseDto> search(Long customerId, ReturnStatus status);

    ReturnResponseDto approve(Long id);

    ReturnResponseDto reject(Long id, String rejectionReason);

    ReturnResponseDto markItemReceived(Long id);

    ReturnResponseDto initiateRefund(Long id, InitiateRefundDto dto);
}
