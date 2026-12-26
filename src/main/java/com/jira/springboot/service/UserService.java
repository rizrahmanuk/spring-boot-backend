package com.jira.springboot.service;

import com.jira.springboot.entity.Privilege;
import com.jira.springboot.entity.Role;
import com.jira.springboot.entity.User;
import com.jira.springboot.repository.PrivilegeRepository;
import com.jira.springboot.repository.RoleRepository;
import com.jira.springboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    boolean alreadySetup = false;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PrivilegeRepository privilegeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PasswordEncoder encoder;

    @Override
    @Transactional(readOnly = true)
    public User loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        Optional<User> userDetail = userRepository.findByUsername(username); // Assuming 'email' is used as username

        // Converting User to UserDetails
//        return userDetail.map(UserDetails::new)
//                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        if(userDetail.isPresent()) {
            return userDetail.get();
        }else{
            throw new UsernameNotFoundException("R-User not found in repository");
        }
    }

    @Transactional
    public String addUser(User newUser) {
        // Encode password before saving the user
//        user.setPassword(encoder.encode(user.getPassword()));
        Optional<User> userExists = userRepository.findByUsername(newUser.getUsername());
        if (userExists.isPresent())
            return "User already exists";

        Privilege readPrivilege
                = createPrivilegeIfNotFound("READ_PRIVILEGE");
        Privilege writePrivilege
                = createPrivilegeIfNotFound("WRITE_PRIVILEGE");

        List<Privilege> adminPrivileges = Arrays.asList(
                readPrivilege, writePrivilege);
        createRoleIfNotFound("ROLE_ADMIN", adminPrivileges);
        createRoleIfNotFound("ROLE_USER", Collections.singletonList(readPrivilege));

        Optional<Role> adminRole = roleRepository.findByName("ROLE_ADMIN");
        User user = new User();
        user.setFirstname(newUser.getFirstname());
        user.setLastname(newUser.getLastname());
        user.setPassword(passwordEncoder.encode(newUser.getPassword()));
        user.setUsername(newUser.getUsername());
        user.setRoles(List.of(adminRole.get()));
        user.setEnabled(true);
        userRepository.save(user);

        alreadySetup = true;
        return "User Added Successfully";
    }

    @Transactional
    Privilege createPrivilegeIfNotFound(String name) {

        Optional<Privilege> privilege = privilegeRepository.findByName(name);
        if (privilege.isEmpty()) {
            privilege = Optional.of(new Privilege(name));
            privilegeRepository.save(privilege.get());
        }
        return privilege.get();
    }

    @Transactional
    Role createRoleIfNotFound(
            String name, Collection<Privilege> privileges) {

        Optional<Role> role = roleRepository.findByName(name);
        if (role.isEmpty()) {
            role = Optional.of(new Role(name));
            role.get().setPrivileges(privileges);
            roleRepository.save(role.get());
        }
        return role.get();
    }

    public User updateUser(User user) {
        Privilege readPrivilege
                = createPrivilegeIfNotFound("READ_PRIVILEGE");
        Privilege writePrivilege
                = createPrivilegeIfNotFound("WRITE_PRIVILEGE");

        List<Privilege> adminPrivileges = Arrays.asList(
                readPrivilege, writePrivilege);
        // Encode password before saving the user
        user.setPassword(encoder.encode(user.getPassword()));
        Collection<Role> listRole= new ArrayList<>();
        user.getRoles().forEach(grantedAuthority -> {

            Role role = createRoleIfNotFound(grantedAuthority.getAuthority(), adminPrivileges);
            listRole.add(roleRepository.save(role));
        });
        user.setRoles(listRole);
        return userRepository.save(user);
        //return "User Updated Successfully";
    }

//    public User updateUser(User user) {
//        // Encode password before saving the user
//        user.setPassword(encoder.encode(user.getPassword()));
//        return userRepository.save(user);
//        //return "User Updated Successfully";
//    }

    public boolean deleteUser(int id) {
        // Encode password before saving the user
        Optional<User> user = userRepository.findById(id);

       if(user.isPresent()){

            userRepository.delete(user.get());
            return true;

        }else {

           return false;
       }
    }

}

