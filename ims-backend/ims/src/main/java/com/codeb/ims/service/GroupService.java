
package com.codeb.ims.service;

import com.codeb.ims.entity.Group;
import com.codeb.ims.repository.GroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GroupService {

    private final GroupRepository groupRepository;

    public GroupService(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    public List<Group> getAllGroups() {
        return groupRepository.findAll();
    }

    public List<Group> getActiveGroups() {
        return groupRepository.findAll()
                .stream()
                .filter(group -> Boolean.TRUE.equals(group.getIsActive()))
                .toList();
    }

    public Group getGroupById(Integer id) {
        return groupRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Group not found with ID: " + id));
    }

    public Group createGroup(String groupName) {

        String name = validateName(groupName);

        if (groupRepository.existsByGroupNameIgnoreCase(name)) {
            throw new IllegalArgumentException(
                    "A group with this name already exists."
            );
        }

        Group group = new Group();
        group.setGroupName(name);
        group.setIsActive(true);

        return groupRepository.save(group);
    }

    public Group updateGroup(Integer id, String groupName) {

        Group group = getGroupById(id);
        String name = validateName(groupName);

        if (groupRepository.existsByGroupNameIgnoreCaseAndGroupIdNot(
                name, id)) {
            throw new IllegalArgumentException(
                    "A group with this name already exists."
            );
        }

        group.setGroupName(name);
        return groupRepository.save(group);
    }

    public Group deactivateGroup(Integer id) {

        Group group = getGroupById(id);
        group.setIsActive(false);

        return groupRepository.save(group);
    }

    public Group activateGroup(Integer id) {

        Group group = getGroupById(id);
        group.setIsActive(true);

        return groupRepository.save(group);
    }

    private String validateName(String groupName) {

        if (groupName == null || groupName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Group name is required."
            );
        }

        return groupName.trim();
    }
}
