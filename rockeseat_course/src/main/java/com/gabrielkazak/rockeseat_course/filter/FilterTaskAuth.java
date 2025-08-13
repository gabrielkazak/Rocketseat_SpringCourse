package com.gabrielkazak.rockeseat_course.filter;


import at.favre.lib.crypto.bcrypt.BCrypt;
import com.gabrielkazak.rockeseat_course.user.IUserRepository;
import com.gabrielkazak.rockeseat_course.user.UserModel;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Base64;

@Component
public class FilterTaskAuth extends OncePerRequestFilter {

    @Autowired
    private IUserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();
        if(path.startsWith("/api/tasks")){
            String auth = request.getHeader("Authorization");
            String pureAuth = auth.substring("Basic".length()).trim();
            byte[] authBytes = Base64.getDecoder().decode(pureAuth);
            String authString = new String(authBytes);
            String[] authParts = authString.split(":");

            String username = authParts[0];
            String password = authParts[1];

            UserModel user = this.userRepository.findByUsername(username);

            if(user == null){
                response.sendError(401);
            } else{
                BCrypt.Result passwordVerify = BCrypt.verifyer().verify(password.toCharArray(), user.getPassword());
                if(passwordVerify.verified){
                    request.setAttribute("idUser", user.getId());
                    filterChain.doFilter(request, response);
                } else{
                    response.sendError(401);
                }
            }
        } else{
            filterChain.doFilter(request, response);
        }
    }
}
