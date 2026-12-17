package org.delcom.ifs25010springboot.domain.repository;

import java.util.List;
import org.delcom.ifs25010springboot.domain.entity.AiSoal;

public interface IGeoAiService {
    List<AiSoal> buatSoal(String prompt);
}
