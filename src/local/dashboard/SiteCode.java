package local.dashboard;

import java.math.BigDecimal;
import java.util.List;

/** What the QR code of a measured bill says here, and what to tell of one that is checked. */
final class SiteCode {
    private SiteCode() { }

    /** At the rates of its list; null if an item has none or a measurement does not suit its unit. */
    static BigDecimal amount(SiteFile file) {
        BigDecimal all=BigDecimal.ZERO; if(file.rows.isEmpty()) return null;
        for(SiteFile.Item item:file.items) { List<SiteFile.Row> rows=file.rows(item.key); if(rows.isEmpty()) continue; BigDecimal sum=quantity(file,item); if(sum==null || item.rate.isEmpty()) return null; all=all.add(EstiBill.amount(sum,item.rate)); }
        return all.setScale(2,java.math.RoundingMode.HALF_UP);
    }
    static BigDecimal quantity(SiteFile file,SiteFile.Item item) {
        BigDecimal sum=BigDecimal.ZERO; try { for(SiteFile.Row row:file.rows(item.key)) if(!row.mark.gone()) { BigDecimal value=Units.quantity(row.cells,Units.of(item)); if(value!=null) sum=sum.add(value); } return sum; } catch(IllegalArgumentException | ArithmeticException wrong) { return null; }
    }
    static int measured(SiteFile file) { int count=0; for(SiteFile.Row row:file.rows) if(!row.mark.gone()) count++; return count; }
    static String title(SiteFile file) { String name=file.work()+(file.name.isEmpty()?"":", "+file.name); return (name.length()>85?name.substring(0,85).trim():name)+(file.correction()?", corrected":""); }
    /** `phone` and `model` are of this phone. */
    static String[] lines(SiteFile file,String phone,String model) { BigDecimal amount=amount(file); return new String[]{amount==null?"":"Amount: INR "+amount.toPlainString(),BillCode.gps(file.latest()),"Measured: "+BillCode.measured("","ARTO",phone,model,file.marks()),BillCode.saved(file.saved)}; }

    /** `mine` is the fingerprint of this phone. */
    static String checked(BillCode code,String mine,String model,List<SiteFile> sheets) {
        if(!code.phone.equals(mine)) return "It was made on another phone. Compare the phone's fingerprint with that on earlier bills from the same person.";
        boolean there=false; for(SiteFile one:sheets) { boolean same=code.title().equals("ARTO "+title(one).replaceAll("\\s+"," ")); there|=same; if(same) { boolean as=true; for(String line:lines(one,mine,model)) as&=line.isEmpty() || ("\n"+code.words+"\n").contains("\n"+line+"\n"); if(as) return "It was made on this phone, and the measurements here are as they were then."; } }
        return there?"It was made on this phone, but the measurements here were changed since.":"It was made on this phone, but the measurements are no longer here.";
    }
}
