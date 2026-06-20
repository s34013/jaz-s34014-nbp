package com.kryhet.jazs34014nbp.repositories;

import com.kryhet.jazs34014nbp.model.NbpExchangeRateQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NbpExchangeRateQueryRepository extends JpaRepository<NbpExchangeRateQuery, Long> {
}
