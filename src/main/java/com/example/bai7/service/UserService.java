package com.example.bai7.service;

import com.example.bai7.configSecurity.MessageQueueManager;
import com.example.bai7.dto.MakeFriendDto;
import com.example.bai7.dto.UserDto;
import com.example.bai7.entity.ChatMessage;
import com.example.bai7.entity.InvalidatedToken;
import com.example.bai7.entity.User;
import com.example.bai7.enumEntity.ErrorEntity;
import com.example.bai7.exception.AppException;
import com.example.bai7.repository.ChatMessageRepository;
import com.example.bai7.repository.InvalidatedTokenRepository;
import com.example.bai7.repository.UserRepository;
import com.example.bai7.response.ApiResponse;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
public class UserService {
    private final SimpMessagingTemplate simpMessagingTemplate;
    final  String UPLOAD_DIR="storage/";
    @Autowired
    UserRepository userRepository;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    InvalidatedTokenRepository invalidatedTokenRepository;
    @Value("${jwt.sign-key}")
    String signKey ;
    @Value("${access_duration}")
    long accessDuration;
    @Value("${refresh_duration}")
    long refreshDuraion;
@Autowired
    ChatMessageRepository chatMessageRepository;
@Autowired
    MessageQueueManager messageQueueManager;
    public UserService(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    public ResponseEntity<List<ChatMessage>> getMessage() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow();

        // Lấy và trả ngay tin nhắn cũ trong DB
        List<ChatMessage> chatMessages = chatMessageRepository.findByReceiver(username);
        for (ChatMessage chatMessage : chatMessages) {
            chatMessage.setStatus("read");
            chatMessageRepository.save(chatMessage);
        }

        // 2. Tiếp tục xử lý poll trong background
        CompletableFuture.runAsync(() -> {
            try {
                ChatMessage newMsg = messageQueueManager.pollMessage(username, 10, TimeUnit.SECONDS);
                if (newMsg != null) {
                    newMsg.setStatus("read");
                    chatMessageRepository.save(newMsg);
                    // Gửi WebSocket hoặc lưu DB tùy logic
                    System.out.println("Tin nhắn mới nhận nền: " + newMsg.getContent());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        return ResponseEntity.ok(chatMessages); // trả về ngay lập tức
    }

    public int sendText(String receiver,String text){
        String username=SecurityContextHolder.getContext().getAuthentication().getName();
        User user=this.userRepository.findByUsername(username).get();
        ChatMessage chatMessage=ChatMessage.builder().
                content(text)
                .type("TEXT")
                .status("unread")
                .sender(username)
                .receiver(receiver)
                .createdAt(LocalDateTime.now())
                .build();
        //kiem tra tinh trang online cua receiver
        /*
        Nếu người nhận online (đang chờ long polling) thì trả lại là 1
§ Nếu người nhận không online thì cho message vào hàng chờ của người
nhận, và trả lại là 2.
§ Nếu người gửi không nằm trong danh sách bạn bè của người nhận thì sẽ
trả lại là 3 và không cho message vào hàng chờ của người nhận
         */
        if(userRepository.findByUsernameAndStatusTrue(username).isPresent()&&user.getFriendList().contains(receiver)){
          this.chatMessageRepository.save(chatMessage);
            messageQueueManager.addMessage(receiver, chatMessage); //đẩy tin nhắn vào hàng đợi người dùng nếu người dùng onl
            return 1;
        }
        else{
            if(!user.getFriendList().contains(receiver)){
                return 3;
            }
            else{
             //khong onl thi luu tin nhan vao hang doi
                this.chatMessageRepository.save(chatMessage);
            }
        }
        return 2;
    }
    public int sendFile(String receiver, MultipartFile file) throws IOException {
      String username=SecurityContextHolder.getContext().getAuthentication().getName();
        Path path = Paths.get(UPLOAD_DIR + file.getOriginalFilename());
        Files.createDirectories(path.getParent());
        Files.write(path, file.getBytes());
        ChatMessage chatMessage=ChatMessage.builder().
                content("http://localhost:8080"+"/download/"+file.getOriginalFilename())
                        .type("MEDIA")
                                .status("unread")
                                        .sender(username)
                                                .receiver(receiver)
                                                        .createdAt(LocalDateTime.now())
                .build();
        User user=this.userRepository.findByUsername(username).get();

        if(userRepository.findByUsernameAndStatusTrue(username).isPresent()&&user.getFriendList().contains(receiver)){
            this.chatMessageRepository.save(chatMessage);
            messageQueueManager.addMessage(receiver, chatMessage);
            return 1;
        }
        else{
            if(!user.getFriendList().contains(receiver)){
                return 3;
            }
            else{
                //khong onl thi luu tin nhan vao hang doi
                this.chatMessageRepository.save(chatMessage);
            }
        }
        return 2;

    }
    public ApiResponse<?> makeNewFriend(MakeFriendDto makeFriendDto){
        String userName= SecurityContextHolder.getContext().getAuthentication().getName();
        User user=userRepository.findByUsername(userName).get();
        List<String> friendList = user.getFriendList();
        if (friendList == null) {
            friendList = new ArrayList<>();
        }
        friendList.add(makeFriendDto.getUserAddName());
        user.setFriendList(friendList);
        this.userRepository.save(user);
        //dong thoi ket ban 2 chieu
        User useElse=this.userRepository.findByUsername(makeFriendDto.getUserAddName()).get();
        List<String> friendListAdd = useElse.getFriendList();
        if(friendListAdd==null){
            friendListAdd=new ArrayList<>();
        }
        friendListAdd.add(userName);
        useElse.setFriendList(friendListAdd);
        this.userRepository.save(useElse);
        return ApiResponse.builder().code(200)
                .message("Add friend successfully with "+makeFriendDto.getUserAddName())
                .build();
    }

public ApiResponse<?> getALlFriends(){
    String userName= SecurityContextHolder.getContext().getAuthentication().getName();
    User user=userRepository.findByUsername(userName).get();
    return  ApiResponse.builder()
            .code(200)
            .result(user.getFriendList())
            .build();
}
    public ApiResponse<?> createNewUser(UserDto userDto){
        if(userRepository.findByUsername(userDto.getUsername()).isPresent()){
            throw new AppException(ErrorEntity.USER_EXISTED);
        }
        User user= User.builder().
                password(passwordEncoder.encode(userDto.getPassword()))
                .username(userDto.getUsername()).
                build();
        this.userRepository.save(user);
        return  ApiResponse.builder()
                        .code(200)
                                .message("Register Successfully!").
                build();
    }
    public ApiResponse<?> login(UserDto userDto){
if(!this.userRepository.findByUsername(userDto.getUsername()).isPresent()){
    throw new AppException(ErrorEntity.USER_NOT_FOUND);
}
User user=this.userRepository.findByUsername(userDto.getUsername()).get();
if(!passwordEncoder.matches(userDto.getPassword(), user.getPassword())){
    throw new AppException(ErrorEntity.PASSWORD_INVALID);
}
user.setStatus(true);
this.userRepository.save(user);
return  ApiResponse.builder().
        code(200)
        .message(generateToken(user))
        .build();
    }

    public String generateToken(User user){
        //jwt : header payload(claims set) signature
        JWSHeader header= new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet jwtClaimsSet=new JWTClaimsSet.Builder()
                .jwtID(UUID.randomUUID().toString())
                .subject(user.getUsername())
                .issueTime(new Date())
                .expirationTime(new Date(Instant.now().plus(accessDuration, ChronoUnit.SECONDS).toEpochMilli()))
                .build();
        Payload payload=new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject=new JWSObject(header,payload);
        try {
            jwsObject.sign(new MACSigner(signKey.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new AppException(ErrorEntity.GENERATETOKEN_ERROR);
        }
    }
public String refresh_token(String token) throws ParseException, JOSEException {

    SignedJWT signedJWT = SignedJWT.parse(token);
    MACVerifier macVerifier = new MACVerifier(signKey.getBytes());
    //kiem tra tai tao lai chu ki tu khoa bi mat  neu khop tra ve ture
    Boolean auth = signedJWT.verify(macVerifier);
    if (invalidatedTokenRepository.findById(signedJWT.getJWTClaimsSet().getJWTID()).isPresent()) {
        throw new AppException(ErrorEntity.CREATE_REFRESH_ERROR);
    }
    //kiem tra thoi han co the refresj
    Date date = new Date(signedJWT.getJWTClaimsSet().getIssueTime().toInstant().plus(refreshDuraion, ChronoUnit.SECONDS).toEpochMilli());
    if (date.before(new Date())) {
        throw new AppException(ErrorEntity.CREATE_REFRESH_ERROR);
    }
    Optional<User> user = this.userRepository.findByUsername(signedJWT.getJWTClaimsSet().getSubject());

    if (user.isPresent()) {
        User userGen = user.get();
        String newToken = generateToken(userGen);
        //dua token cu vao blackList de no khong the sd lai de refresh
        InvalidatedToken invalidatedToken = InvalidatedToken.builder().
                id(signedJWT.getJWTClaimsSet().getJWTID())
                .expiredTime(signedJWT.getJWTClaimsSet().getExpirationTime()).
                build();
        this.invalidatedTokenRepository.save(invalidatedToken);
        return newToken;
    }
    return "can't create token";
}
    public ApiResponse<?> logout(String token) throws ParseException, JOSEException {
        //kiem tra tinh hop le cua token
            SignedJWT signedJWT = SignedJWT.parse(token);
            MACVerifier macVerifier = new MACVerifier(signKey.getBytes());
            boolean auth=signedJWT.verify(macVerifier);
            Date expiredTime=signedJWT.getJWTClaimsSet().getExpirationTime();
            if(auth&&expiredTime.after(new Date())){
                InvalidatedToken invalidatedToken=InvalidatedToken.builder().
                        id(signedJWT.getJWTClaimsSet().getJWTID())
                        .expiredTime(signedJWT.getJWTClaimsSet().getExpirationTime()).
                        build();
                invalidatedTokenRepository.save(invalidatedToken);
            }
            String username=SecurityContextHolder.getContext().getAuthentication().getName();
            User user=userRepository.findByUsername(username).get();
            user.setStatus(false);
            this.userRepository.save(user);
            return ApiResponse.builder().
                    code(200)
                            .result("logout successfuly").
                    build();
    }
}