package com.winwintest.data.controller;

import com.winwintest.data.dto.TransformRequest;
import com.winwintest.data.dto.TransformResponse;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api")
public class TransformController {

    @PostMapping("/transform")
    public TransformResponse transform(@RequestBody TransformRequest request) {
        log.info("Transforming request");
        String in = StringUtils.isBlank(request.text()) ? "" : request.text();
        String out = StringUtils.isBlank(in) ? "" : "transformed " + in.trim();
        log.info("Transformed {} to {}", in, out);
        return new TransformResponse(out);
    }
}
