package org.kashkinov.springtestprojectwithagent.controller;

import org.kashkinov.springtestprojectwithagent.dto.RandomResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// todo:: тестовый сервис, нужно убрать
@RestController
@RequestMapping("/api/v1")
@Deprecated
public class RandomController {

    @GetMapping("/random")
    public RandomResponse getRandomNumber() {
        return new RandomResponse((int) (Math.random() * 100));
    }
}