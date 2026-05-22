package com.bangjek.service;

import com.bangjek.DTO.request.RegisterRequest;
import com.bangjek.DTO.response.UserResponse;
import com.bangjek.entity.CustomerProfile;
import com.bangjek.entity.DriverProfile;
import com.bangjek.entity.Role;
import com.bangjek.entity.User;
import com.bangjek.repository.CustomerProfileRepository;
import com.bangjek.repository.DriverProfileRepository;
import com.bangjek.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

@ApplicationScoped
public class UserService {
    @Inject
    UserRepository userRepository;
    @Inject
    DriverProfileRepository driverProfileRepository;
    @Inject
    CustomerProfileRepository customerProfileRepository;

    private UserResponse mapToResponse(User user) {
        UserResponse resp = new UserResponse();
        resp.id = user.getId();
        resp.name = user.getName();
        resp.email = user.getEmail();
        resp.phone = user.getPhone();
        resp.role = user.getRole();
        resp.createdAt = user.getCreatedAt();
        return resp;
    }

    @Transactional
    public UserResponse create(RegisterRequest request){

        if(userRepository.existsByEmail(request.email)){
            throw new BadRequestException("Email already exists");
        }
        if(userRepository.existsByPhone(request.phone)){
            throw new BadRequestException("Phone already exists");
        }
        User user = new User();
        user.setName(request.name);
        String hashed = BCrypt.hashpw(request.password, BCrypt.gensalt());
        user.setPassword(hashed);
        user.setEmail(request.email);
        user.setPhone(request.phone);
        user.setRole(request.role);

        userRepository.persist(user);

        switch (user.getRole()){
            case DRIVER:
                DriverProfile driver = new DriverProfile();
                driver.setUser(user);
                driver.setVehicleType("DEFAULT"); // sementara
                driver.setLicensePlate("DEFAULT");
                driverProfileRepository.persist(driver);
                break;

            case CUSTOMER:
                CustomerProfile customer = new CustomerProfile();
                customer.setUser(user);
                customer.setAddress("DEFAULT");
                customerProfileRepository.persist(customer);
                break;

            default:
                break;
        }

        return  mapToResponse(user);
    }

   // TODO: Ngoding functionGetAll bersama

    public List<UserResponse> getAll() {
        List<User> users = userRepository.listAll();
        List<UserResponse> responses = new ArrayList<>();
        for (User user : users) {
            responses.add(mapToResponse(user));
        }
        return responses;
    }

    // TODO: Ngoding functionGetById bersama
    public UserResponse getUserById(Long id){
        User user = userRepository.findById(id);
        if(user == null){
            throw new NotFoundException("User not found");
        }
        return  mapToResponse(user);
    }

    // TODO: Buat method Update, handle perubahan role (hapus profile lama & buat baru)
    @Transactional
    public UserResponse update(Long id, RegisterRequest request){
        User user = userRepository.findById(id);
        if(user == null){
            throw new NotFoundException("User not found");
        }

        Role oldRole = user.getRole();

        user.setName(request.name);
        user.setEmail(request.email);
        user.setPhone(request.phone);
        user.setRole(request.role);

        if(request.password != null && !request.password.isBlank()){
            String hashed = BCrypt.hashpw(request.password, BCrypt.gensalt());
            user.setPassword(hashed);
        }

        // HANYA JIKA ROLE BERUBAH
        if(oldRole != request.role){

            //HAPUS PROFILE LAMA
            switch (oldRole){
                case DRIVER:
                    driverProfileRepository.find("user", user)
                            .firstResultOptional()
                            .ifPresent(driverProfileRepository::delete);
                    break;

                case CUSTOMER:
                    customerProfileRepository.find("user", user)
                            .firstResultOptional()
                            .ifPresent(customerProfileRepository::delete);
                    break;
            }

            //BUAT PROFILE BARU
            switch (request.role){
                case DRIVER:
                    DriverProfile driver = new DriverProfile();
                    driver.setUser(user);
                    driver.setVehicleType("DEFAULT");
                    driver.setLicensePlate("DEFAULT");
                    driverProfileRepository.persist(driver);


                case CUSTOMER:
                    CustomerProfile customer = new CustomerProfile();
                    customer.setUser(user);
                    customer.setAddress("DEFAULT");
                    customerProfileRepository.persist(customer);
                    break;

                default:
                    break;
            }
        }

        return mapToResponse(user);
    }


    @Transactional
    public void delete(Long id){
        User user = userRepository.findById(id);
        if(user == null){
            throw new NotFoundException("User not found");
        }

        // hapus profile dulu
        DriverProfile driver = driverProfileRepository
                .find("user.id", user.getId())
                .firstResult();

        if(driver != null){
            driverProfileRepository.delete(driver);
        }

        CustomerProfile customer = customerProfileRepository
                .find("user.id", user.getId())
                .firstResult();

        if(customer != null){
            customerProfileRepository.delete(customer);
        }

        userRepository.delete(user);
    }

}
