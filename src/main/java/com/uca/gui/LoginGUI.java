package com.uca.gui;

import freemarker.template.TemplateException;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class LoginGUI {

    public static String getLoginPage(String error) throws TemplateException, IOException {
        Map<String, Object> input = new HashMap<>();
        if (error != null && !error.isEmpty()) {
            input.put("error", error);
        }
        return TemplateFactory.render(input, "login/login.ftl");
    }

    public static String getSigninPage() throws TemplateException, IOException {
        Map<String, Object> input = new HashMap<>();
        return TemplateFactory.render(input, "login/signin.ftl");
    }
}