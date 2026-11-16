package com.orbinexa.erp.util;
import com.orbinexa.erp.entity.DocSequence;
import com.orbinexa.erp.repository.DocSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class SequenceGeneratorUtil {

    private final DocSequenceRepository sequenceRepository;

    @Transactional
    public String nextNumber(String prefix) {
        DocSequence seq = sequenceRepository.findById(prefix).orElseGet(() -> new DocSequence(prefix, 0L));
        long nextVal = seq.getCurrentVal() + 1;
        seq.setCurrentVal(nextVal);
        sequenceRepository.save(seq);
        return String.format("%s-%06d", prefix, nextVal);
    }
}
