package com.mountreachsolution.libmanageadmin.POJO;

public class PaymentModel {

    String id, name, email, contact, memberhip, deudate, paymentmode, paymentstatus, amount;

    public PaymentModel(String id, String name, String email, String contact,
                        String memberhip, String deudate,
                        String paymentmode, String paymentstatus, String amount) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.contact = contact;
        this.memberhip = memberhip;
        this.deudate = deudate;
        this.paymentmode = paymentmode;
        this.paymentstatus = paymentstatus;
        this.amount = amount;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getContact() { return contact; }
    public String getMemberhip() { return memberhip; }
    public String getDeudate() { return deudate; }
    public String getPaymentmode() { return paymentmode; }
    public String getPaymentstatus() { return paymentstatus; }
    public String getAmount() { return amount; }


}

