package com.setservicesinc.api.service;

import com.setservicesinc.api.dto.CompanyRequest;
import com.setservicesinc.api.dto.CompanyResponse;
import com.setservicesinc.api.exception.BadRequestException;
import com.setservicesinc.api.exception.ResourceNotFoundException;
import com.setservicesinc.api.model.Company;
import com.setservicesinc.api.model.User;
import com.setservicesinc.api.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll()
                .stream()
                .map(CompanyResponse::from)
                .toList();
    }

    public CompanyResponse getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", id));
        return CompanyResponse.from(company);
    }

    @Transactional
    public CompanyResponse createCompany(CompanyRequest request) {
        if (companyRepository.existsByName(request.name().trim())) {
            throw new BadRequestException("Company name already exists");
        }

        Company company = Company.builder()
                .name(request.name().trim())
                .phone(request.phone())
                .address(request.address())
                .city(request.city())
                .state(request.state())
                .zip(request.zip())
                .active(true)
                .build();

        company = companyRepository.save(company);
        return CompanyResponse.from(company);
    }

    @Transactional
    public CompanyResponse updateCompany(Long id, CompanyRequest request, User user) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", id));

        // Only admins of this company can update it
        if (!user.getCompany().getId().equals(id)) {
            throw new BadRequestException("You can only update your own company");
        }

        company.setName(request.name().trim());
        company.setPhone(request.phone());
        company.setAddress(request.address());
        company.setCity(request.city());
        company.setState(request.state());
        company.setZip(request.zip());

        company = companyRepository.save(company);
        return CompanyResponse.from(company);
    }
}
