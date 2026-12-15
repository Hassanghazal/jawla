package com.hassan.jawla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;

final class RecordUi {
    private RecordUi() { }

    static void delete(Activity a,String id,String title,Runnable run) {
        String record=title==null||title.trim().isEmpty()?id:id+" · "+title.trim();
        show(new AlertDialog.Builder(a).setTitle(Strings.f("record.deleteTitle",record)).setMessage(Strings.t("record.deleteBody"))
                .setNegativeButton(Strings.t("settings.cancel"),null).setPositiveButton(Strings.t("record.delete"),(d,b)->run.run()));
    }
    static void emptyTrash(Activity a,int count,Runnable run) {
        show(new AlertDialog.Builder(a).setTitle(Strings.t("record.emptyTrash"))
                .setMessage(Strings.f("record.emptyTrashWarning",Ui.number(count)))
                .setNegativeButton(Strings.t("settings.cancel"),null)
                .setPositiveButton(Strings.t("record.emptyTrash"),(d,b)->run.run()));
    }
    static void show(AlertDialog.Builder builder) {
        AlertDialog d=builder.show();
        if(d.getWindow()!=null) d.getWindow().getDecorView().setLayoutDirection(Theme.layoutDir());
    }
    static void notice(Activity a,String key) { Toast.makeText(a,Strings.t(key),Toast.LENGTH_SHORT).show(); }
    static TextView action(Context a,String label,int color,View.OnClickListener run) {
        TextView view=Ui.text(a,label,12,color,true);
        view.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        view.setMinHeight(Ui.dp(a,Theme.TOUCH));
        view.setPadding(Ui.dp(a,10),0,Ui.dp(a,10),0);
        view.setOnClickListener(run);
        return view;
    }
    static String event(Context c,JSONObject row,boolean capa) {
        switch(row.optString("action","")) {
            case "move": return Strings.t("record.event.move")+"\n"+Strings.f("record.event.before",location(c,row.optJSONObject("oldLocation")))
                        +"\n"+Strings.f("record.event.after",location(c,row.optJSONObject("newLocation")));
            case "archive": return Strings.t("record.event.archive")+" · "+change(row,capa);
            case "delete": return Strings.t("record.event.delete")+" · "+change(row,capa);
            case "restore": return Strings.t("record.event.restore")+" · "+change(row,capa);
            case "unarchive": return Strings.t("record.event.unarchive")+" · "+change(row,capa);
            default:return "";
        }
    }
    private static String change(JSONObject row,boolean capa) {
        String from=row.optString("from",""),to=row.optString("to","");
        return Strings.f("record.event.transition",capa?Capa.statusAr(from):Issues.statusAr(from),capa?Capa.statusAr(to):Issues.statusAr(to));
    }
    private static String location(Context c,JSONObject row) {
        if(row==null) return Strings.t("record.notSet");
        String code=row.optString("area",""), category=row.optString("category","");
        String area=empty(Ui.areaName(code,row.optString("areaName",code)));
        return area+" / "+empty(Issues.categoryName(c,category))+" / "+empty(row.optString("line",""))+" / "+empty(row.optString("equipment",""));
    }
    private static String empty(String s) {return s.isEmpty()?Strings.t("record.notSet"):s;}
}
