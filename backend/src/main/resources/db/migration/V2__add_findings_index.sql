CREATE INDEX idx_submissions_user_created ON code_submissions(user_id, created_at DESC);
CREATE INDEX idx_findings_submission_severity ON review_findings(submission_id, severity);
