
package com.codeb.ims.service;

import com.codeb.ims.entity.Chain;
import com.codeb.ims.entity.Group;
import com.codeb.ims.repository.BrandRepository;
import com.codeb.ims.repository.ChainRepository;
import com.codeb.ims.repository.GroupRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ChainService {

    private final ChainRepository chainRepository;
    private final GroupRepository groupRepository;
    private final BrandRepository brandRepository;

    public ChainService(
            ChainRepository chainRepository,
            GroupRepository groupRepository,
            BrandRepository brandRepository
    ) {
        this.chainRepository = chainRepository;
        this.groupRepository = groupRepository;
        this.brandRepository = brandRepository;
    }

    public List<Chain> getAllChains() {
        return chainRepository.findAll();
    }

    public List<Chain> getChainsByGroup(Integer groupId) {

        if (!groupRepository.existsById(groupId)) {
            throw new IllegalArgumentException("Group not found.");
        }

        return chainRepository.findAllByGroup_GroupId(groupId);
    }

    public Chain getChainById(Integer id) {
        return chainRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Chain not found with ID: " + id
                        ));
    }

    public Chain createChain(
            String companyName,
            String gstnNumber,
            Integer groupId
    ) {

        String name = validateCompanyName(companyName);
        String gstn = validateGstn(gstnNumber);

        if (chainRepository.existsByGstnNumberIgnoreCase(gstn)) {
            throw new IllegalArgumentException(
                    "A company with this GSTN already exists."
            );
        }

        Group group = getActiveGroup(groupId);

        Chain chain = new Chain();
        chain.setCompanyName(name);
        chain.setGstnNumber(gstn);
        chain.setGroup(group);
        chain.setIsActive(true);

        return chainRepository.save(chain);
    }

    public Chain updateChain(
            Integer id,
            String companyName,
            String gstnNumber,
            Integer groupId
    ) {

        Chain chain = getChainById(id);

        if (!Boolean.TRUE.equals(chain.getIsActive())) {
            throw new IllegalArgumentException(
                    "An inactive Chain cannot be updated."
            );
        }

        String name = validateCompanyName(companyName);
        String gstn = validateGstn(gstnNumber);

        if (chainRepository.existsByGstnNumberIgnoreCaseAndChainIdNot(
                gstn, id
        )) {
            throw new IllegalArgumentException(
                    "Another company already uses this GSTN."
            );
        }

        Group group = getActiveGroup(groupId);

        chain.setCompanyName(name);
        chain.setGstnNumber(gstn);
        chain.setGroup(group);

        return chainRepository.save(chain);
    }

    public Chain deactivateChain(Integer id) {

        Chain chain = getChainById(id);

        if (!Boolean.TRUE.equals(chain.getIsActive())) {
            throw new IllegalArgumentException(
                    "This Chain is already inactive."
            );
        }

        if (brandRepository.existsByChain_ChainId(id)) {
            throw new IllegalArgumentException(
                    "This Chain cannot be deleted because it is linked to a Brand."
            );
        }

        chain.setIsActive(false);

        return chainRepository.save(chain);
    }

    private Group getActiveGroup(Integer groupId) {

        if (groupId == null) {
            throw new IllegalArgumentException(
                    "Please select a Group."
            );
        }

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Selected Group does not exist.")
                );

        if (!Boolean.TRUE.equals(group.getIsActive())) {
            throw new IllegalArgumentException(
                    "You can only select an active Group."
            );
        }

        return group;
    }

    private String validateCompanyName(String companyName) {

        if (companyName == null || companyName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Company name is required."
            );
        }

        return companyName.trim();
    }

    private String validateGstn(String gstnNumber) {

        if (gstnNumber == null || gstnNumber.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "GSTN number is required."
            );
        }

        String gstn = gstnNumber.trim().toUpperCase(Locale.ROOT);

        String gstnPattern =
                "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$";

        if (!gstn.matches(gstnPattern)) {
            throw new IllegalArgumentException(
                    "Please enter a valid 15-character GSTIN."
            );
        }

        return gstn;
    }
}
