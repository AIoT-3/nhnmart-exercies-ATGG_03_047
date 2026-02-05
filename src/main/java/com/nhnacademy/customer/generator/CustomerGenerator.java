/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + ... (저작권 문구 생략) ...
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.customer.generator;

import com.devskiller.jfairy.Fairy;
import com.devskiller.jfairy.producer.person.Person;
import com.nhnacademy.customer.domain.Customer;
import com.nhnacademy.nhnmart.entring.EnteringQueue;
import lombok.extern.slf4j.Slf4j;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 회원생성 후 대기열에 등록합니다.
 */
@Slf4j
public class CustomerGenerator implements Runnable {

    // NhnMart 입장 대기열
    private EnteringQueue enteringQueue;

    // 회원 번호 Id 생성 (멀티스레드 환경에서 안전한 번호표 기계 역할)
    private AtomicLong atomicId;

    // 회원이 보유한 default money
    private final static int DEFAULT_MONEY = 10_00000;

    public CustomerGenerator(EnteringQueue enteringQueue) {
        // TODO#4-1 enteringQueue null이면 'IllegalArgumentException'이 발생하는지 검증합니다.
        if (enteringQueue == null) {
            throw new IllegalArgumentException("EnteringQueue는 null일 수 없습니다.");
        }

        // TODO#4-2 enteringQueue, atomicId를 0으로 초기화합니다.
        this.enteringQueue = enteringQueue;
        this.atomicId = new AtomicLong(0); // 0부터 시작하도록 초기화
    }

    @Override
    public void run() {
        /* TODO#4-4 generate() 메서드를 이용해서 customer를 생성하고 enteringQueue에 등록합니다.
            - while 조건을 수정하세요.
            - 1초 간격으로 회원을 enteringQueue의 대기열에 등록합니다.
        */
        // 인터럽트(중지 신호)가 오기 전까지 계속 반복
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // 1. 손님 생성
                Customer customer = generate();

                // 2. 대기열에 등록
                enteringQueue.addCustomer(customer);
                log.info("손님 생성 및 대기열 등록: {}", customer);

                // 3. 1초 대기 (1000밀리초)
                Thread.sleep(1000);

            } catch (InterruptedException e) {
                // 잠자는 도중(sleep)에 종료 신호를 받으면 루프를 탈출합니다.
                log.info("CustomerGenerator 스레드가 종료되었습니다.");
                Thread.currentThread().interrupt(); // 인터럽트 상태 복구
                break;
            }
        }
    }

    private Customer generate() {
        /* TODO#4-3 Customer 객체를 생성 후 반환합니다.
            - Customer 객체의 id는 atomicId를 사용하여 구현
            - 회원이름은 랜덤으로 생성됩니다.
            - 회원이름 생성 시 https://github.com/Devskiller/jfairy 이용해서 구현합니다.
         */

        // 1. ID 생성: atomicId를 1 증가시키고 값을 가져옴 (동시성 문제 해결)
        long id = atomicId.incrementAndGet();

        // 2. 랜덤 이름 생성 (Jfairy 라이브러리 사용)
        Fairy fairy = Fairy.create();
        Person person = fairy.person();
        String name = person.getFullName(); // 랜덤한 전체 이름 가져오기

        // 3. Customer 객체 생성 및 반환
        return new Customer(id, name, DEFAULT_MONEY);
    }
}