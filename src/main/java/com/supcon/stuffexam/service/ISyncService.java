package com.supcon.stuffexam.service;

import org.springframework.scheduling.annotation.Scheduled;

import javax.servlet.http.HttpServletRequest;

public interface ISyncService {

    //@Scheduled(cron = "0 * * * * ?")
    void autoSyncUs();
}
