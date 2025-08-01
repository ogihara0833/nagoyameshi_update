package com.example.nagoyameshi.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.nagoyameshi.constant.MembershipType;
import com.example.nagoyameshi.entity.Role;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.form.SignupForm;
import com.example.nagoyameshi.form.UserEditForm;
import com.example.nagoyameshi.repository.RoleRepository;
import com.example.nagoyameshi.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    
    // 🔍 検索系
    // すべてのユーザーを取得
    public List<User> findAll() {
        return userRepository.findAll();
    }

    // IDでユーザーを検索
    public Optional<User> findById(Integer id) {
        return userRepository.findById(id);
    }

    // メールアドレスでユーザーを検索（重複チェック・ログイン用）
    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(userRepository.findByEmail(email));
    }

    // 📝 作成系
    // 新規ユーザーを登録（会員登録）
    @Transactional
    public User create(SignupForm form) {
        User user = new User();
        user.setName(form.getName());
        user.setPhoneNumber(form.getPhoneNumber());
        user.setEmail(form.getEmail());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setEnabled(false);

        String roleName = form.getMembershipType() == MembershipType.PREMIUM ? "PREMIUM" : "FREE";
        Role role = roleRepository.findByName(roleName);
        user.setRole(role);

        return userRepository.save(user);
    }

    // 会員を有効化（メール認証完了時）
    @Transactional
    public void enable(User user) {
        user.setEnabled(true);
        userRepository.save(user);
    }

   
    // 🔧 更新系
    // ユーザー情報を更新
    public User update(User user) {
        return userRepository.save(user);
    }

    // パスワードだけを更新
    public void updatePassword(Integer userId, String encodedPassword) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setPassword(encodedPassword);
            userRepository.save(user);
        });
    }

    // ❌ 削除系
    // ユーザーを削除（退会処理）
    public void deleteById(Integer id) {
        userRepository.deleteById(id);
    }

    // ✅ バリデーション系
    // パスワードと確認用パスワードが一致するか
    public boolean isSamePassword(String password, String confirmation) {
        return password.equals(confirmation);
    }

    // メールアドレスが既に登録済みかどうか
    public boolean isEmailRegistered(String email) {
        return userRepository.findByEmail(email) != null;
    }
    
    @Transactional
    public void update(UserEditForm form) {
        User user = userRepository.getReferenceById(form.getId());

        user.setName(form.getName());
        user.setPhoneNumber(form.getPhoneNumber());
        user.setEmail(form.getEmail());

        userRepository.save(user);
    }
    
    public boolean isEmailChanged(UserEditForm form) {
        User user = userRepository.getReferenceById(form.getId());
        return !user.getEmail().equals(form.getEmail());
    }


}
