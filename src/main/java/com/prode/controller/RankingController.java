package com.prode.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.prode.common.BaseResponse;
import com.prode.dto.ranking.RankingItemResponse;
import com.prode.service.interfaces.IRankingService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ranking")
@RequiredArgsConstructor
@Tag(name = "Ranking", description = "Tabla de posiciones global (RF7)")
public class RankingController {

    private final IRankingService rankingService;

    @GetMapping
    public ResponseEntity<BaseResponse<List<RankingItemResponse>>> global() {
        return ResponseEntity.ok(BaseResponse.ok(rankingService.global(), "Ranking global obtenido"));
    }
}
