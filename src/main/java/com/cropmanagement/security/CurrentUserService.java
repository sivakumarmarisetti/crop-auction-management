package com.cropmanagement.security;

import com.cropmanagement.entity.User;

public interface CurrentUserService {

    User getCurrentUser();

    String getCurrentUserEmail();

    Long getCurrentUserId();
}