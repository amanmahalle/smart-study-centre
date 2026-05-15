package com.mountreachsolution.libmanageadmin.POJO;

public class PojoStudentDataAll {

         String id, name, number, email, address, adharno, domain, roomtype,
                paymentmode, username, password, setNo, image,status;

        public PojoStudentDataAll(String id, String name, String number, String email, String address,
                       String adharno, String domain, String roomtype, String paymentmode,
                       String username, String password, String setNo, String image,String status) {

            this.id = id;
            this.name = name;
            this.number = number;
            this.email = email;
            this.address = address;
            this.adharno = adharno;
            this.domain = domain;
            this.roomtype = roomtype;
            this.paymentmode = paymentmode;
            this.username = username;
            this.password = password;
            this.setNo = setNo;
            this.image = image;
            this.status = status;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getNumber() { return number; }
        public String getEmail() { return email; }
        public String getAddress() { return address; }
        public String getAdharno() { return adharno; }
        public String getDomain() { return domain; }
        public String getRoomtype() { return roomtype; }
        public String getPaymentmode() { return paymentmode; }
        public String getUsername() { return username; }
        public String getPassword() { return password; }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSetNo() { return setNo; }
        public String getImage() { return image; }


}
