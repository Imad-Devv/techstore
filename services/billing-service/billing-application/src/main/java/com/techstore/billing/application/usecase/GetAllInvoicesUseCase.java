package com.techstore.billing.application.usecase;

import com.techstore.billing.application.dto.InvoiceResponse;
import com.techstore.billing.application.mapper.InvoiceMapper;
import com.techstore.billing.domain.port.InvoiceRepositoryPort;
import com.techstore.common.application.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetAllInvoicesUseCase implements UseCase<Void, List<InvoiceResponse>> {

    private final InvoiceRepositoryPort invoiceRepository;
    private final InvoiceMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponse> execute(Void input) {
        log.debug("Getting all invoices");

        return invoiceRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }
}