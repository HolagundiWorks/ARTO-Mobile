package local.dashboard;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Arrays;
import java.util.Collections;

/** What a measured bill comes to, where it is tagged, and what its QR code says and is told of it. */
public final class SiteCodeTest {
    private static void is(Object want,Object got) { if(!want.equals(got)) throw new AssertionError("Wanted "+want+", got "+got); }
    public static void main(String[] none) throws Exception {
        KeyPairGenerator maker=KeyPairGenerator.getInstance("EC"); maker.initialize(256); KeyPair pair=maker.generateKeyPair();
        String phone=BillCode.phone(java.util.Base64.getEncoder().encodeToString(pair.getPublic().getEncoded())); SiteFile file=SiteFile.own("p","s","Synthetic House",1); file.name="First bill"; file.saved=1798089120000L; is(true,SiteCode.amount(file)==null);
        file.items.add(new SiteFile.Item("a","Flooring","sq m","100.50",new Shape())); file.items.add(new SiteFile.Item("b","Doors","Nos","2000",new Shape())); file.items.add(new SiteFile.Item("c","Not measured","Nos","",new Shape()));
        String[][] cells={{"Hall","","4","2.5",""},{"Room","","2","2",""},{"Door","3","","",""}}; for(int i=0;i<3;i++) { SiteFile.Row row=new SiteFile.Row(i<2?"a":"b","r"+i,cells[i]); if(i<2) row.mark.seal=Seal.make(pair.getPrivate(),pair.getPublic(),file.place(row),row.key,row.cells,15.1+i/10d,76.2,8,1798089120000L+i*1000); file.rows.add(row); }
        is("7407.00",SiteCode.amount(file).toPlainString()); is(3,SiteCode.measured(file)); is("15.200000,76.200000",file.latest().place);
        BillCode code=BillCode.make(pair.getPrivate(),pair.getPublic(),"ARTO",SiteCode.title(file),SiteCode.lines(file,phone,"M1")); is("ARTO Synthetic House, First bill",code.title()); is("INR 7407.00",code.get("Amount")); is("ARTO M1 "+phone+", some unknown",code.get("Measured")); is(phone,code.phone); is(code.text,BillCode.read(code.text).text); Qr.of(code.text);
        SiteFile back=file.correct("s2",1); back.of=""; back.saved=file.saved;
        is(true,SiteCode.checked(code,code.phone,"M1",Collections.singletonList(back)).contains("as they were then")); is(true,SiteCode.checked(code,"other","M1",Arrays.asList(back)).contains("another phone")); is(true,SiteCode.checked(code,code.phone,"M1",Collections.emptyList()).contains("no longer here"));
        back.saved+=1000; is(true,SiteCode.checked(code,code.phone,"M1",Arrays.asList(back)).contains("changed since")); back.rows.get(2).cells[1]="4"; is("9407.00",SiteCode.amount(back).toPlainString());
        // Without a rate there is no amount; one taken out counts for nothing.
        file.rows.get(1).mark.change=Mark.GONE; is("7005.00",SiteCode.amount(file).toPlainString()); is("15.100000,76.200000",file.latest().place); file.rows.add(new SiteFile.Row("c","r9","","1","","","")); is(true,SiteCode.amount(file)==null); is("",SiteCode.lines(file,phone,"M1")[0]);
        SiteFile longest=SiteFile.own("p","s",new String(new char[300]).replace('\0','w'),1); BillCode wide=BillCode.make(pair.getPrivate(),pair.getPublic(),"ARTO",SiteCode.title(longest),SiteCode.lines(longest,phone,"M1")); is(true,BillCode.read(wide.text)!=null); Qr.of(wide.text);
        System.out.println("SiteCodeTest passed");
    }
}
