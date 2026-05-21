package com.example.library.service;

import com.example.library.domain.Member;
import com.example.library.domain.enums.MemberStatus;
import com.example.library.dto.member.MemberRequest;
import com.example.library.dto.member.MemberResponse;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.MemberRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> list() {
        return memberRepository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse get(Long id) {
        return toResponse(findMember(id));
    }

    @Transactional
    public MemberResponse create(MemberRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Member email already exists");
        }
        Member member = new Member();
        apply(member, request);
        if (member.getStatus() == null) {
            member.setStatus(MemberStatus.ACTIVE);
        }
        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = findMember(id);
        memberRepository.findByEmail(request.email())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Member email already exists");
                });
        apply(member, request);
        return toResponse(member);
    }

    @Transactional
    public MemberResponse deactivate(Long id) {
        Member member = findMember(id);
        member.setStatus(MemberStatus.INACTIVE);
        return toResponse(member);
    }

    Member findMember(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
    }

    private void apply(Member member, MemberRequest request) {
        member.setName(request.name().trim());
        member.setEmail(request.email().trim().toLowerCase());
        member.setStatus(request.status() == null ? MemberStatus.ACTIVE : request.status());
    }

    private MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getName(),
                member.getEmail(),
                member.getStatus(),
                member.getCreatedAt(),
                member.getUpdatedAt()
        );
    }
}
