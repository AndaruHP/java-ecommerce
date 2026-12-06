CREATE TABLE profiles (
    id UUID NOT NULL,
    keycloak_subject VARCHAR(64) NOT NULL,
    display_name VARCHAR(200) NOT NULL,
    CONSTRAINT profiles_pkey PRIMARY KEY (id),
    CONSTRAINT profiles_keycloak_subject_key UNIQUE (keycloak_subject)
);

CREATE TABLE addresses (
    id UUID NOT NULL,
    profile_id UUID NOT NULL,
    line1 VARCHAR(200) NOT NULL,
    city VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    CONSTRAINT addresses_pkey PRIMARY KEY (id),
    CONSTRAINT addresses_profile_id_fkey FOREIGN KEY (profile_id) REFERENCES profiles (id)
);

CREATE TABLE seller_applications (
    id UUID NOT NULL,
    profile_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT seller_applications_pkey PRIMARY KEY (id),
    CONSTRAINT seller_applications_profile_id_key UNIQUE (profile_id),
    CONSTRAINT seller_applications_profile_id_fkey FOREIGN KEY (profile_id) REFERENCES profiles (id)
);
