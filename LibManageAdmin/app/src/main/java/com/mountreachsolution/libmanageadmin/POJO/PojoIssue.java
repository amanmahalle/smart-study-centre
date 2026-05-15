package com.mountreachsolution.libmanageadmin.POJO;

public class PojoIssue {


        String id, name, email, dis, image;

        public PojoIssue(String id, String name, String email, String dis, String image) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.dis = dis;
            this.image = image;
        }

        public String getId() { return id; }

        public String getName() { return name; }

        public String getEmail() { return email; }

        public String getDis() { return dis; }

        public String getImage() { return image; }
    }

