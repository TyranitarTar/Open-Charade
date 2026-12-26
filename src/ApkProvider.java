package dk.tiltparty.game;

import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

// Only the verified update can be read, through a temporary URI grant.
public class ApkProvider extends ContentProvider {
 static final Uri URI=Uri.parse("content://dk.tiltparty.game.updates/"+Release.FILE);
 static final String TYPE="application/vnd.android.package-archive";
 static File file(Context c){return new File(c.getCacheDir(),Release.FILE);}
 public boolean onCreate(){return true;}
 public String getType(Uri uri){return URI.equals(uri)?TYPE:null;}
 public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
  if(!URI.equals(uri)||!"r".equals(mode))throw new FileNotFoundException();
  return ParcelFileDescriptor.open(file(getContext()),ParcelFileDescriptor.MODE_READ_ONLY);
 }
 public Cursor query(Uri uri,String[] columns,String where,String[] args,String sort){
  if(!URI.equals(uri))return null;
  if(columns==null)columns=new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};
  MatrixCursor result=new MatrixCursor(columns);
  MatrixCursor.RowBuilder row=result.newRow();
  for(String col:columns){
   if(OpenableColumns.SIZE.equals(col))row.add(file(getContext()).length());
   else row.add(OpenableColumns.DISPLAY_NAME.equals(col)?Release.FILE:null);
  }
  return result;
 }
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 public int update(Uri u,ContentValues v,String w,String[] a){throw new UnsupportedOperationException();}
 public int delete(Uri u,String w,String[] a){throw new UnsupportedOperationException();}
}
