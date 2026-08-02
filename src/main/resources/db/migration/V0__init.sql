create extension if not exists pgcrypto;

create table "recipe_category" (
                                      id uuid primary key default gen_random_uuid(),
                                      label VARCHAR(255) NOT NULL,
                                      img VARCHAR(255) NOT NULL,
                                      created_at timestamptz NOT NULL DEFAULT now(),
                                      updated_at timestamptz NOT NULL DEFAULT now(),
                                      version BIGINT NOT NULL DEFAULT 0,
                                      deleted BOOLEAN NOT NULL DEFAULT false
);

create table "recipe_subcategory" (
                               id uuid primary key default gen_random_uuid(),
                               label VARCHAR(255) NOT NULL,
                               img VARCHAR(255) NOT NULL,
                               id_recipe_category UUID NOT NULL REFERENCES recipe_category,
                               created_at timestamptz NOT NULL DEFAULT now(),
                               updated_at timestamptz NOT NULL DEFAULT now(),
                               version BIGINT NOT NULL DEFAULT 0,
                               deleted BOOLEAN NOT NULL DEFAULT false
);

create table "ingredient" (
                              id uuid primary key default gen_random_uuid(),
                              label VARCHAR(255) NOT NULL,
                              created_at timestamptz NOT NULL DEFAULT now(),
                              updated_at timestamptz NOT NULL DEFAULT now(),
                              version BIGINT NOT NULL DEFAULT 0,
                              deleted BOOLEAN NOT NULL DEFAULT false
);

create table "recipe" (
                          id uuid primary key default gen_random_uuid(),
                          title VARCHAR(255) NOT NULL,
                          parts INT,
                          description VARCHAR(10000),
                          img VARCHAR(255),
                          id_recipe_subcategory UUID NOT NULL REFERENCES recipe_subcategory,
                          created_at timestamptz NOT NULL DEFAULT now(),
                          updated_at timestamptz NOT NULL DEFAULT now(),
                          version BIGINT NOT NULL DEFAULT 0,
                          deleted BOOLEAN NOT NULL DEFAULT false
);

create table "recipe_ingredient" (
                          id uuid primary key default gen_random_uuid(),
                          id_recipe UUID NOT NULL REFERENCES recipe ON DELETE CASCADE,
                          id_ingredient UUID NOT NULL REFERENCES ingredient,
                          quantity VARCHAR(255),
                          created_at timestamptz NOT NULL DEFAULT now(),
                          updated_at timestamptz NOT NULL DEFAULT now(),
                          version BIGINT NOT NULL DEFAULT 0,
                          deleted BOOLEAN NOT NULL DEFAULT false
);

create table "sync_log" (
                          id uuid primary key default gen_random_uuid(),
                          entity_name VARCHAR(50) NOT NULL,
                          entity_id UUID NOT NULL,
                          operation VARCHAR(10) NOT NULL,
                          version BIGINT NOT NULL,
                          device_id VARCHAR(64),
                          created_at timestamptz NOT NULL DEFAULT now()
);

create index index_recipe_category__recipe_subcategory on recipe_subcategory (id_recipe_category);
create index index_recipe__recipe_subcategory on recipe (id_recipe_subcategory);
create index index_recipe_ingredient__recipe on recipe_ingredient (id_recipe);
create index index_recipe_ingredient__ingredient on recipe_ingredient (id_ingredient);
create index index_sync_log__created_at on sync_log (created_at);
create index index_sync_log__entity on sync_log (entity_name, entity_id, created_at);
