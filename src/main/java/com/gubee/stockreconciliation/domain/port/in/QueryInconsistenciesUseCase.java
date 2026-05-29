package com.gubee.stockreconciliation.domain.port.in;

import com.gubee.stockreconciliation.domain.model.PendingEvent;
import java.util.List;

public interface QueryInconsistenciesUseCase {

    List<PendingEvent> listAll();
}
