package com.realestate.leasetenant.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.realestate.leasetenant.model.Payment;

public interface PaymentRepository extends JpaRepository<Payment,Integer>{

}
