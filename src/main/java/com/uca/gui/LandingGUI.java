package com.uca.gui;

import com.uca.entity.UserEntity;
import freemarker.template.TemplateException;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class LandingGUI {

    public static String getLandingPage(UserEntity connectedUser) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        input.put("connectedUser", connectedUser);

        return TemplateFactory.render(input, "landing/landing.ftl");
    }
}
