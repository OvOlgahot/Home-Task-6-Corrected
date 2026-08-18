package homeTask4.services;

import homeTask4.models.UserDTO;
import homeTask4.repo.IUserDAO;
import homeTask4.repo.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Service
public class UserService {

    @Autowired
    private IUserDAO userRepo;
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    public UserDTO saveUserService(UserDTO userDTO) {
        ModelMapper modelMapper=new ModelMapper();
        User user = modelMapper.map(userDTO, User.class);
        try {
            if (user!= null) {
                userRepo.save(user);
                User userSaved=userRepo.findByName(userDTO.getName()).orElse(null);
            return userSaved!=null ? modelMapper.map(userSaved, UserDTO.class): null;
            }
        }catch(Exception e){
            logger.error("Имя не уникально: {}", userDTO.getName(), e);
           }
        return null;
    }


    public List<UserDTO> allUserService(){
        List<UserDTO> listUserDTO=new ArrayList<>();
        List<User> listUser=userRepo.findAll();
        if (listUser.isEmpty()) return listUserDTO;
        for (User el : listUser) {
            ModelMapper modelMapper=new ModelMapper();
            listUserDTO.add(modelMapper.map(el, UserDTO.class));
        }
    return listUserDTO;
    }


    public UserDTO updateUserService(Long id, UserDTO userDTO){
        User userOld=userRepo.findById(id).orElse(null);
        if (userOld==null) return null;
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        userOld.setName(userDTO.getName());
        userOld.setEmail(userDTO.getEmail());
        userOld.setCreatedAt(now);
        userOld.setAge(userDTO.getAge());
        userRepo.save(userOld);
        ModelMapper modelMapper=new ModelMapper();
    return modelMapper.map(userOld, UserDTO.class);
    }


    public UserDTO removeUserService(Long id){
        User userOld=userRepo.findById(id).orElse(null);
        if (userOld==null) return null;
        userRepo.delete(userOld);
        ModelMapper modelMapper=new ModelMapper();
    return modelMapper.map(userOld, UserDTO.class);
    }


    public UserDTO findByIdService(Long id){
        User foundedUser=userRepo.findById(id).orElse(null);
        ModelMapper modelMapper=new ModelMapper();
    return  foundedUser!=null? modelMapper.map(foundedUser, UserDTO.class) : null;
    }
}
