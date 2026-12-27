-- Run once against the existing krikbuzz_live database before starting the
-- updated application. If match_cycle is already present, skip the ADD COLUMN.
ALTER TABLE predictions
    ADD COLUMN match_cycle INT NOT NULL DEFAULT 1;

-- The previous unique key allowed only one prediction per user/match/innings/over.
-- Replace it so users can predict the same over again in a later demo cycle.
ALTER TABLE predictions
    DROP INDEX uk_user_match_innings_over;

ALTER TABLE predictions
    ADD CONSTRAINT uk_user_match_innings_over_cycle
    UNIQUE (user_email, match_id, match_cycle, innings, over_number);
