package com.devsuperior.dsmeta.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.devsuperior.dsmeta.dto.SaleReportMinDTO;
import com.devsuperior.dsmeta.dto.SaleSummaryMinDTO;
import net.bytebuddy.asm.Advice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.devsuperior.dsmeta.dto.SaleMinDTO;
import com.devsuperior.dsmeta.entities.Sale;
import com.devsuperior.dsmeta.repositories.SaleRepository;

@Service
public class SaleService {

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
	private SaleRepository repository;
	
	public SaleMinDTO findById(Long id) {
		Optional<Sale> result = repository.findById(id);
		Sale entity = result.get();
		return new SaleMinDTO(entity);
	}

    public Page<SaleReportMinDTO> generateReport(String minDate, String maxDate, String name, Pageable pageable){
        List<LocalDate> dates = generateDates(minDate, maxDate);
        Page<SaleReportMinDTO> result = repository.generateReport(dates.get(1), dates.get(0), name, pageable);
        return result;
    }

    public Page<SaleSummaryMinDTO> generateSummary(String minDate, String maxDate, Pageable pageable){
        List<LocalDate> dates = generateDates(minDate, maxDate);
        Page<SaleSummaryMinDTO> result = repository.generateSummary(dates.get(1), dates.get(0), pageable);
        return result;
    }

    private List<LocalDate> generateDates(String minDate, String maxDate) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate newMaxDate;
        LocalDate newMinDate;

        if (maxDate.equals("")){
            newMaxDate = LocalDate.ofInstant(Instant.now(), ZoneId.systemDefault());
            dates.add(newMaxDate);
        } else {
            newMaxDate = LocalDate.parse(maxDate, formatter);
            dates.add(newMaxDate);
        }

        if (minDate.equals("")) {
            newMinDate = newMaxDate.minusYears(1L);
            dates.add(newMinDate);
        } else {
            newMinDate = LocalDate.parse(minDate, formatter);
            dates.add(newMinDate);
        }

        return dates;
    }
}
