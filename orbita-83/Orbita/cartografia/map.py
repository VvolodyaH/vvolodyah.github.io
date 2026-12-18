import json,struct,math
from PIL import Image,ImageDraw
coast=[]
mask=Image.new('1',(3600,1800))
d=ImageDraw.Draw(mask)
for f in json.load(open('cartografia/land.json'))['features']:
 for i,ring in enumerate(f['geometry']['coordinates']):
  d.polygon([((x+180)*10,(90-y)*10) for x,y in ring],fill=i==0)
  coast.extend([(x,y,1 if j==0 else 0) for j,(x,y) in enumerate(ring)])
for y in range(-84,85,2):
 for x in range(-179,180,max(2,round(2/math.cos(math.radians(y))))):
  if mask.getpixel(((x+180)*10,(90-y)*10)):coast.append((x,y,2))
with open('app/src/main/assets/earth.bin','wb') as out:
 out.write(struct.pack('>i',len(coast)))
 for x,y,m in coast:out.write(struct.pack('>hhB',round(x*100),round(y*100),m))
print(len(coast))
