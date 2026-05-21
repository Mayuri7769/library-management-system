package com.example.library.service;

import com.example.library.domain.Member;
import com.example.library.domain.enums.MemberStatus;
import com.example.library.dto.PageResponse;
import com.example.library.dto.member.MemberRequest;
import com.example.library.dto.member.MemberResponse;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.MemberRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final AuditLogService auditLogService;

    public MemberService(MemberRepository memberRepository, AuditLogService auditLogService) {
        this.memberRepository = memberRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public PageResponse<MemberResponse> list(Pageable pageable) {
        return PageResponse.from(memberRepository.findAllBy(pageable).map(this::toResponse));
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
        Member saved = memberRepository.save(member);
        auditLogService.record("MEMBER_CREATED", "Member", saved.getId(), "Created member " + saved.getEmail());
        return toResponse(saved);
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
        auditLogService.record("MEMBER_UPDATED", "Member", member.getId(), "Updated member " + member.getEmail());
        return toResponse(member);
    }

    @Transactional
    public MemberResponse deactivate(Long id) {
        Member member = findMember(id);
        member.setStatus(MemberStatus.INACTIVE);
        auditLogService.record("MEMBER_DEACTIVATED", "Member", member.getId(), "Deactivated member " + member.getEmail());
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
