import sys
from fontTools.ttLib import TTFont
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.pens.recordingPen import DecomposingRecordingPen
src, out = sys.argv[1:3]
f = TTFont(src); cm = f.getBestCmap(); gs = f.getGlyphSet(); g = f['glyf']; hm = f['hmtx']
A = cm[ord('A')]; b = g[A]; W = hm[A][0]
print('upm', f['head'].unitsPerEm, 'A', b.xMin, b.yMin, b.xMax, b.yMax, 'adv', W, 'asc', f['hhea'].ascent, 'ponto', hm[cm[ord('.')]][0], 'faltam', [c for c in "?!,.+-:/~ Ç" if ord(c) not in cm])
top, L, R = b.yMax, b.xMin, b.xMax; H = b.yMax - b.yMin; e = H * .075; y = top + H * .07; m = (L + R) / 2; w = R - L
def poli(*p): return [(round(a), round(c)) for a, c in p]
def barra(x1, y1, x2, y2): return poli((x1, y1), (x1, y1 + e), (x2, y2 + e), (x2, y2))
marca = {
 'til': [barra(m - w*.34, y, m - w*.03, y + e*1.1), barra(m + w*.03, y, m + w*.34, y + e*1.1)],
 'agudo': [barra(m - w*.08, y, m + w*.24, y + e*1.4)], 'grave': [barra(m - w*.24, y + e*1.4, m + w*.08, y)],
 'circ': [barra(m - w*.3, y, m - w*.02, y + e*1.4), barra(m + w*.02, y + e*1.4, m + w*.3, y)],
 'ced': [barra(m - w*.1, -H*.07 - e*1.5 + b.yMin, m + w*.12, -H*.07 - e + b.yMin)],
}
novo = {'Ã':'til','Õ':'til','Á':'agudo','É':'agudo','Í':'agudo','Ó':'agudo','Ú':'agudo','À':'grave','Â':'circ','Ê':'circ','Ô':'circ','Ç':'ced'}
base = dict(zip('ÃÕÁÉÍÓÚÀÂÊÔÇ', 'AOAEIOUAAEOC')); ordem = f.getGlyphOrder()[:]
def area(p): return sum(p[i][0]*p[(i+1)%len(p)][1] - p[(i+1)%len(p)][0]*p[i][1] for i in range(len(p)))
for ch, k in novo.items():
    pen = TTGlyphPen(None); rec = DecomposingRecordingPen(gs); gs[cm[ord(base[ch])]].draw(rec); rec.replay(pen)
    for p in marca[k]:
        if area(p) > 0: p = p[::-1]
        pen.moveTo(p[0]); [pen.lineTo(q) for q in p[1:]]; pen.closePath()
    n = 'uni%04X' % ord(ch); g[n] = pen.glyph(); hm[n] = hm[cm[ord(base[ch])]]
    if n not in ordem: ordem.append(n)
    for t in f['cmap'].tables:
        if t.isUnicode(): t.cmap[ord(ch)] = n

# letras com diagonal: traços mais grossos, para "VEZ" e "500K" ficarem legíveis
rec8 = DecomposingRecordingPen(gs); gs[cm[ord('8')]].draw(rec8); cont=[]
for op,a in rec8.value:
    if op=='moveTo': cont.append([])
    cont[-1].append((op,a))
def cx(c):
    P=[q for o,a in c for q in a]; xs=[q[0] for q in P]; ys=[q[1] for q in P]; return (min(xs)+max(xs))/2,(min(ys)+max(ys))/2
midx,midy=(b.xMin+b.xMax)/2,522
seg={}
for c in cont:
    x,yy=cx(c)
    k = ('T' if yy>800 else 'B' if yy<200 else ('g1' if x<midx-40 else 'g2' if x>midx+40 else 'g')) if abs(x-midx)<200 else (('L' if x<midx else 'R')+('t' if yy>midy else 'b'))
    seg[k]=c
print('segmentos', sorted(seg))
xa,xb=b.xMin+135,b.xMax-135; yt,yb,g_=870,175,28; t_=62
def d(x1,y1,x2,y2): return [(round(x1-t_),y1),(round(x1+t_),y1),(round(x2+t_),y2),(round(x2-t_),y2)]
mu,md=midy+g_,midy-g_
esq,dir_=b.xMin+62,b.xMax-62
desenho={
 'K':(['Lt','Lb'],[d(dir_-t_+40,1000,midx-50,mu),d(midx-50,md,dir_-t_+40,45)]),
 'V':(['Lt','Rt'],[d(esq+20,md,midx-35,45),d(dir_-20,md,midx+35,45)]),
 'Z':(['T','B'],[d(xb,yt,midx+15,mu),d(midx-15,md,xa,yb)]),
 'R':(['T','Lt','Rt','Lb','g1','g2','g'],[d(midx+10,md-45,dir_-20,45)]),
 'N':(['Lt','Rt','Lb','Rb'],[d(xa+45,yt+40,midx-20,mu),d(midx+20,md,xb-45,yb-40)]),
 'M':(['Lt','Rt','Lb','Rb'],[d(xa+35,yt+40,midx-25,mu+20),d(xb-35,yt+40,midx+25,mu+20)]),
}
for ch,(ss,ds) in desenho.items():
    pen=TTGlyphPen(None)
    for k in ss:
        for op,a in seg.get(k,[]): getattr(pen,op)(*a)
    for P in ds:
        if sum(P[i][0]*P[(i+1)%4][1]-P[(i+1)%4][0]*P[i][1] for i in range(4))>0: P=P[::-1]
        pen.moveTo(P[0]); [pen.lineTo(q) for q in P[1:]]; pen.closePath()
    for c in (ch,ch.lower()): g[cm[ord(c)]]=pen.glyph()
g[cm[ord('0')]]=g[cm[ord('O')]]
f.setGlyphOrder(ordem)
for r in f['name'].names:
    if r.nameID in (1, 3, 4, 6, 16): r.string = 'Visor14'
f['name'].setName('Visor14: fonte modificada, com acentos, a partir de um trabalho de keshikan sob a SIL OFL 1.1', 10, 3, 1, 0x409)
f.flavor = 'woff2'; f.save(out)
