-- study_history.last_session_id 에 UNIQUE 를 건다. StudyHistory.lastSessionId (unique = true) 와 대응한다.
--
-- 한 학습 세션(sessionId)의 완주는 한 행에만 기록돼야 한다.
-- V7 에서 기존 행은 'legacy-{id}' 로 채웠으므로 값이 겹치지 않아 그대로 제약을 걸 수 있다.
ALTER TABLE public.study_history
    ADD CONSTRAINT uk_study_history_last_session_id UNIQUE (last_session_id);
