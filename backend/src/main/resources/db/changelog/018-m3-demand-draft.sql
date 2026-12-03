--liquibase formatted sql

--changeset m3:1
CREATE TABLE demand (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL,
    requester_name VARCHAR(255) NOT NULL,
    requester_email VARCHAR(255),
    delivery_lead VARCHAR(255) NOT NULL,
    requested_date DATE NOT NULL,
    registered_by UUID NOT NULL,
    required_role VARCHAR(255) NOT NULL,
    required_seniority VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    number_of_resources INTEGER NOT NULL CHECK (number_of_resources >= 1),
    request_source VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL CHECK (status IN ('DRAFT')),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT fk_demand_project FOREIGN KEY (project_id) REFERENCES project(id),
    CONSTRAINT fk_demand_user FOREIGN KEY (registered_by) REFERENCES "user"(id),
    CONSTRAINT chk_demand_dates CHECK (start_date <= end_date)
);
CREATE INDEX idx_demand_project_id ON demand(project_id);
--rollback DROP TABLE demand;

--changeset m3:2
CREATE TABLE demand_skill (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    demand_id UUID NOT NULL,
    skill_id UUID NOT NULL,
    CONSTRAINT fk_demand_skill_demand FOREIGN KEY (demand_id) REFERENCES demand(id),
    CONSTRAINT fk_demand_skill_skill FOREIGN KEY (skill_id) REFERENCES skill(id),
    CONSTRAINT uq_demand_skill UNIQUE (demand_id, skill_id)
);
CREATE INDEX idx_demand_skill_skill_id ON demand_skill(skill_id);
--rollback DROP TABLE demand_skill;

--changeset m3:3
CREATE TABLE demand_status_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    demand_id UUID NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    changed_by UUID NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT now(),
    reason TEXT,
    CONSTRAINT fk_demand_status_history_demand FOREIGN KEY (demand_id) REFERENCES demand(id),
    CONSTRAINT fk_demand_status_history_user FOREIGN KEY (changed_by) REFERENCES "user"(id)
);
CREATE INDEX idx_demand_status_history_demand_id ON demand_status_history(demand_id);
--rollback DROP TABLE demand_status_history;

--changeset m3:4
ALTER TABLE demand_status_history
    ADD CONSTRAINT chk_demand_history_old_status CHECK (old_status IS NULL OR old_status IN ('DRAFT')),
    ADD CONSTRAINT chk_demand_history_new_status CHECK (new_status IN ('DRAFT'));
--rollback ALTER TABLE demand_status_history DROP CONSTRAINT chk_demand_history_old_status, DROP CONSTRAINT chk_demand_history_new_status;
