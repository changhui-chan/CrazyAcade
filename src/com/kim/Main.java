package com.kim;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.ImageIcon;
import javax.swing.JFrame;


public class Main extends JFrame {
	private static final int SCREEN_WIDTH=720;
	private static final int SCREEN_HEIGHT=720;

	private static final int BOMB_SIZE=40;


	private int ct;
	private int cnt;

	private int movingFixel=20;
	private int movingFixelMax = 5;
	private int fastMovingFixel = 5;

	private int PLAYER_X=400;
	private int PLAYER_Y=240;

	private int bombMaximum = 4;
	private int bombMinimum = 1;

	private int bLenght=1;
	private int bLenghtMax=3;

	private int itemCnt = 5;

	private List<Bomb> bombList = new CopyOnWriteArrayList<>();
	private List<BoxLocation> boxL = new CopyOnWriteArrayList<>();
	private List<item> itemList = new CopyOnWriteArrayList<>();

	private Image screenImage;
	private Graphics screenGraphic;

	private Image gameBackground = new ImageIcon("/C:/Users/W44485 사이버 지식 정보방/eclipse-workspace/CrazyAcadeProject/src/images/mapbg1.png").getImage();
	private Image player = new ImageIcon(Main.class.getResource("/images/bazzi_front.png")).getImage();

	//모든 풍선 한 번 씩 나오게 함. 이걸로 바꾸고 싶으면 addKeyListends VK_SPACE부분 new Bomb()인자값을 수정할 것
	private String[] bombIcon = {"Bomb031icon.png","Bomb110icon.png","Bomb162icon.png","Bomb253icon.png","Bomb189icon.png","Bomb361icon.png","Bomb211icon.png","Bomb127icon.png","Bomb338icon.png","Bomb302icon.png","greenBomb.png","starBomb.png"};
	private String[] items = {"","","bubble.png","fluid.png","speed.png","shoese.png","glove.png"};

	private UpMove upMove = new UpMove();
	private DownMove downMove = new DownMove();
	private LeftMove leftMove = new LeftMove();
	private RightMove rightMove = new RightMove();

	private boolean upFlag = true;
	private boolean downFlag = true;
	private boolean leftFlag = true;
	private boolean rightFlag = true;

	public Main() {

		setTitle("크레이지 아케이드");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(SCREEN_WIDTH, SCREEN_HEIGHT);
		setLocationRelativeTo(null);
		setResizable(false);
		setLayout(null);	

		//"caribian.mp3" "biliage.mp3" "factory.mp3" "loby.mp3" "login.mp3" "pangland.mp3"
		Music introMusic = new Music("biliage.mp3",true);
		introMusic.start();


		boxLocationMake();

		addKeyListener(new KeyAdapter() {

			@Override
			public void keyReleased(KeyEvent e) {
				int keycode = e.getKeyCode();


				switch(keycode) {
				case KeyEvent.VK_UP:
					upMove.interrupt();
					upMove = new UpMove();
					upFlag = true;
					break;

				case KeyEvent.VK_DOWN:
					downMove.interrupt();
					downMove = new DownMove();
					downFlag = true;
					break;

				case KeyEvent.VK_LEFT:

					leftMove.interrupt();
					leftMove = new LeftMove();
					leftFlag = true;
					break;

				case KeyEvent.VK_RIGHT:

					rightMove.interrupt();
					rightMove = new RightMove();
					rightFlag = true;
					break;
				}

			}

			@Override
			public void keyPressed(KeyEvent e) {
				int keycode = e.getKeyCode();

				L:
					switch(keycode) {
					case KeyEvent.VK_UP:
						player = new ImageIcon("/C:/Users/W44485 사이버 지식 정보방/eclipse-workspace/CrazyAcadeProject/src/images/bazzi_back.png").getImage();
						//System.out.println("플레이어 좌표 : "+PLAYER_X + " "+ PLAYER_Y);


						for(BoxLocation b : boxL) {
							if(PLAYER_X<=b.getBoxX()+35 && PLAYER_X>=b.getBoxX()-25 && PLAYER_Y>=b.getBoxY()+20)
								if(PLAYER_Y-5<b.getBoxY()+20 ){break L;}	
						}

						if(upFlag) {
							upMove.start();
							upFlag = false;
						}
						
						
						break;

					case KeyEvent.VK_DOWN:
						player = new ImageIcon("/C:/Users/W44485 사이버 지식 정보방/eclipse-workspace/CrazyAcadeProject/src/images/bazzi_front.png").getImage();
						//System.out.println("플레이어 좌표 : "+PLAYER_X + " "+ PLAYER_Y);


						for(BoxLocation b : boxL) {
							if(PLAYER_X<=b.getBoxX()+35 && PLAYER_X>=b.getBoxX()-25 && PLAYER_Y<=b.getBoxY()-55)
								if(PLAYER_Y+5>b.getBoxY()-55){break L;}			
						}

						if(downFlag) {
							downMove.start();
							downFlag = false;
						}
						
						break;

					case KeyEvent.VK_LEFT:
						player = new ImageIcon("/C:/Users/W44485 사이버 지식 정보방/eclipse-workspace/CrazyAcadeProject/src/images/bazzi_left.png").getImage();
						//System.out.println("플레이어 좌표 : "+PLAYER_X + " "+ PLAYER_Y);

						for(BoxLocation b : boxL) {
							if(PLAYER_X>=b.getBoxX()+35 && PLAYER_Y<b.getBoxY()+20 && PLAYER_Y>=b.getBoxY()-50)
								if(PLAYER_X-5<b.getBoxX()+35 ){break L;}			
						}

						if(leftFlag) {
							leftMove.start();
							leftFlag = false;
						}
						
						break;

					case KeyEvent.VK_RIGHT:
						player = new ImageIcon("/C:/Users/W44485 사이버 지식 정보방/eclipse-workspace/CrazyAcadeProject/src/images/bazzi_right.png").getImage();
						//System.out.println("플레이어 좌표 : "+PLAYER_X + " "+ PLAYER_Y);

						for(BoxLocation b : boxL) {
							if(PLAYER_X<=b.getBoxX()-35 && PLAYER_Y<b.getBoxY()+20 && PLAYER_Y>=b.getBoxY()-50)
								if(PLAYER_X+5>b.getBoxX()-35 ){break L;}				
						}

						if(rightFlag) {
							rightMove.start();
							rightFlag = false;
						}
						
						break;

					case KeyEvent.VK_SPACE:

						//물풍선 제한
						if(ct>=bombMinimum)
							break;

						//상자에 물풍선 놓기 방지
						for(BoxLocation b : boxL) {
							if((b.getBoxX() == PLAYER_X/BOMB_SIZE*BOMB_SIZE) && (b.getBoxY() == (PLAYER_Y/BOMB_SIZE+1)*BOMB_SIZE)){
								break L;
							}
						}

						//물풍선 중복 방지 처리
						for(Bomb m : bombList) {
							if((m.getBombX() == PLAYER_X/BOMB_SIZE*BOMB_SIZE) && (m.getBombY()== ((PLAYER_Y/BOMB_SIZE+1)*BOMB_SIZE))) {
								if(!m.isbFlag())
									break L;
							}
						}

						/*
						  - 물풍선 
						 "Bomb031icon.png" "Bomb110icon.png" "Bomb162icon.png" "Bomb253icon.png" 
						 "Bomb189icon.png" "Bomb361icon.png" "Bomb211icon.png" "Bomb127icon.png" 
						 "Bomb338icon.png" "Bomb302icon.png" "greenBomb.png" "starBomb.png"
						  bombIcon[cnt]
						 */
						Bomb b = new Bomb(PLAYER_X,PLAYER_Y,"Bomb302icon.png",ct);

						ct++;


						//물풍선 총 개수 카운팅
						cnt++;
						if(cnt==12)
							cnt=0;
						b.start();

						//	System.out.println("물풍선 좌표 : "+ b.getBombX()+" "+b.getBombY());
						bombList.add(b);
						break;

					case KeyEvent.VK_Q:
						System.exit(0);
						break;

					}

				for(item i : itemList) {
					if((Math.abs(i.getItemX()-PLAYER_X) <=15) && (Math.abs(i.getItemY()-PLAYER_Y) <=15)) {
						effected(i.getItemName());
						itemList.remove(i);
					}
				}
			}
		});

		setVisible(true);

		setFocusable(true);
		requestFocus();
	}

	class UpMove extends Thread{

		@Override
		public void run() {
			try {
				while(true) {

					for(BoxLocation b : boxL) {
						if(PLAYER_X<=b.getBoxX()+35 && PLAYER_X>=b.getBoxX()-25 && PLAYER_Y>=b.getBoxY()+20)
							if(PLAYER_Y-5<b.getBoxY()+20 ){
								upFlag=true;
								interrupt();
							}	
					}
					
					PLAYER_Y -=1;
					sleep(movingFixel);
				}
			} catch (Exception e) {
				System.out.println();
			}
		}
	}

	class DownMove extends Thread{

		@Override
		public void run() {
			try {
				while(true) {

					for(BoxLocation b : boxL) {
						if(PLAYER_X<=b.getBoxX()+35 && PLAYER_X>=b.getBoxX()-25 && PLAYER_Y<=b.getBoxY()-55)
							if(PLAYER_Y+5>b.getBoxY()-55){
								downFlag = true;
								interrupt();
							}			
					}
					PLAYER_Y +=1;
					sleep(movingFixel);
				}
			} catch (Exception e) {
				System.out.println();
			}
		}
	}

	class LeftMove extends Thread{

		@Override
		public void run() {
			try {
				while(true) {
					for(BoxLocation b : boxL) {
						if(PLAYER_X>=b.getBoxX()+35 && PLAYER_Y<b.getBoxY()+20 && PLAYER_Y>=b.getBoxY()-50)
							if(PLAYER_X-5<b.getBoxX()+35 ){
								leftFlag = true;
								interrupt();
							}			
					}

					PLAYER_X -=1;
					sleep(movingFixel);
				}
			} catch (Exception e) {
				System.out.println();
			}
		}
	}

	class RightMove extends Thread{

		@Override
		public void run() {
			try {
				while(true) {

					for(BoxLocation b : boxL) {
						if(PLAYER_X<=b.getBoxX()-35 && PLAYER_Y<b.getBoxY()+20 && PLAYER_Y>=b.getBoxY()-50)
							if(PLAYER_X+5>b.getBoxX()-35 ){
								rightFlag = true;
								interrupt();
							}				
					}
					PLAYER_X +=1;
					sleep(movingFixel);
				}
			} catch (Exception e) {
				System.out.println();
			}
		}
	}


	public void effected(String name){
		switch(name) {
		case "bubble.png":
			if(bombMinimum<bombMaximum)
				bombMinimum++;
			break;

		case "fluid.png":
			if(bLenght<bLenghtMax)
				bLenght++;
			break;

		case "glove.png":
			break;

		case "shoese.png":
			break;

		case "speed.png":
			if(movingFixel>movingFixelMax)
				movingFixel-=fastMovingFixel; 
			break;

		}
	}

	public void paint(Graphics g) {
		screenImage = createImage(SCREEN_WIDTH,SCREEN_HEIGHT);
		screenGraphic = screenImage.getGraphics();
		screenDraw((Graphics2D)screenGraphic);

		g.drawImage(screenImage, 0, 0, null);
		repaint();
	}

	public void screenDraw(Graphics2D g){


		paintComponents(g);

		g.drawImage(gameBackground, 0, 0,SCREEN_WIDTH,SCREEN_HEIGHT,null);

		for(Bomb b : bombList) {
			if(b.isCbFlag()) {
				bombList.remove(b);
			}
		}



		for(Bomb b : bombList) {
			//			if(ct==0) {
			//				b.setBc(null);
			//				b.setBl(null);
			//				b.setBr(null);
			//				b.setBu(null);
			//				b.setBd(null);
			//				
			//			}

			g.drawImage(b.getBc(), b.getBombX(), b.getBombY(),this);

			for(int i=1; i<=bLenght; i++) {
				g.drawImage(b.getBl(), b.getBombX()-(BOMB_SIZE*i), b.getBombY(),this);
				g.drawImage(b.getBr(), b.getBombX()+(BOMB_SIZE*i), b.getBombY(),this);
				g.drawImage(b.getBu(), b.getBombX(), b.getBombY()-(BOMB_SIZE*i),this);
				g.drawImage(b.getBd(), b.getBombX(), b.getBombY()+(BOMB_SIZE*i),this);
			}

		}


		for(BoxLocation b : boxL) {
			g.drawImage(b.getBox(), b.getBoxX(), b.getBoxY(), this);

		}

		for(item i : itemList) {
			g.drawImage(i.getItemImage(), i.getItemX(),i.getItemY(),this);
		}


		g.drawImage(player, PLAYER_X, PLAYER_Y, this);	
		this.repaint();

	}

	class Bomb extends Thread{
		private Image bc, bl, br, bu, bd;
		private int bombX, bombY,bNum;

		private boolean bFlag=false ,cbFlag=false;

		public Bomb() {

		}

		public Bomb(int bombX, int bombY,String name,int ct) {

			bc = new ImageIcon("/C:/Users/W44485 사이버 지식 정보방/eclipse-workspace/CrazyAcadeProject/src/images/"+name).getImage();

			//물풍선을 이쁘게 정렬하기 위한 로직. 물풍선 사이즈의 단위의 픽셀에만 물풍선이 생성되도록 조정
			this.bombX = bombX/BOMB_SIZE*BOMB_SIZE;
			this.bombY = (bombY/BOMB_SIZE+1)*BOMB_SIZE;
			this.bNum=ct;
		}

		@Override
		synchronized public void run() {

			try {
				System.out.println("\n 현재 클래스의 bNum 값 : "+ bNum + "\n------------------");

				bFlag=false;
				wait(3000);
				System.out.println(bNum +" 번째 폭탄이 터집니다\n-------------------");

				bFlag=true;				

				int a =0;

				for(int j=bNum; j<bombList.size(); j++) {
					System.out.println("j의 값 : "+j+"\n-----------------");
					for(Bomb i : bombList) {
						System.out.println("i의 Bomb 클래스 bNum 값 : " + i.getbNum()+"\n---------------------");

						if(j != (i.getbNum())) {
							if(((Math.abs(bombList.get(j).getBombX() - i.getBombX())) <= (BOMB_SIZE*bLenght)) 
									&& ((Math.abs(bombList.get(j).getBombY() - i.getBombY())) == 0)
									|| (((Math.abs(bombList.get(j).getBombX() - i.getBombX())) == 0) 
											&& ((Math.abs(bombList.get(j).getBombY() - i.getBombY())) <= (BOMB_SIZE*bLenght)))) 
							{

								bombList.get(j).setbFlag(true);
								bombList.get(i.getbNum()).setbFlag(true);
								System.out.println((i.getbNum())+" 번 째 Bomb bNum을 가진 폭탄의 플래그가 변경 되었습니다..\n---------------------------");
								if(j<i.getbNum())
									a++;
							}
						}
					}
					if(a==0) 
						break;
					a=0;
				}


				int flagCnt =0;

				for(Bomb b : bombList) {
					if(b.isbFlag()) {

						b.getBombX(); b.getBombY();

						for(BoxLocation l : boxL) {

							for(int i=1; i<=bLenght; i++) {
								int rnt = (int)(Math.random()*itemCnt);
								//위쪽
								if((l.getBoxX()==b.getBombX()) && (l.getBoxY()==(b.getBombY()-(BOMB_SIZE*i)))) {
									itemList.add(new item(l.getBoxX(),l.getBoxY(), new ImageIcon(Main.class.getResource("/images/"+items[rnt])).getImage(),items[rnt]));
									boxL.remove(l);
								}

								//아래쪽
								if((l.getBoxX()==b.getBombX()) && (l.getBoxY()==(b.getBombY()+(BOMB_SIZE*i)))) {
									itemList.add(new item(l.getBoxX(),l.getBoxY(), new ImageIcon(Main.class.getResource("/images/"+items[rnt])).getImage(),items[rnt]));
									boxL.remove(l);
								}

								//왼쪽
								if((l.getBoxX()==(b.getBombX()-(BOMB_SIZE*i))) && (l.getBoxY()==(b.getBombY()))) {
									itemList.add(new item(l.getBoxX(),l.getBoxY(), new ImageIcon(Main.class.getResource("/images/"+items[rnt])).getImage(),items[rnt]));
									boxL.remove(l);
								}

								//오른쪽
								if((l.getBoxX()==(b.getBombX()+(BOMB_SIZE*i))) && (l.getBoxY()==(b.getBombY()))) {
									itemList.add(new item(l.getBoxX(),l.getBoxY(), new ImageIcon(Main.class.getResource("/images/"+items[rnt])).getImage(),items[rnt]));
									boxL.remove(l);
								}
							}
						}

						b.setBc(new ImageIcon(Main.class.getResource("/images/bcenter.png")).getImage());
						b.setBl(new ImageIcon(Main.class.getResource("/images/bleft.png")).getImage());
						b.setBr(new ImageIcon(Main.class.getResource("/images/bright.png")).getImage());
						b.setBu(new ImageIcon(Main.class.getResource("/images/bup.png")).getImage());
						b.setBd(new ImageIcon(Main.class.getResource("/images/bdown.png")).getImage());
						flagCnt++;


						//물풍선 닿이면 물방울
						for(int i=1; i<=bLenght; i++) {

							//위쪽 아래쪽
							if( (Math.abs( PLAYER_X- b.getBombX() ) < BOMB_SIZE) &&  ( (Math.abs( PLAYER_Y- b.getBombX()  ) ) < ( BOMB_SIZE+(BOMB_SIZE*i) ) ) ) {
								player = new ImageIcon(Main.class.getResource("/images/bazzi_dead.png")).getImage();
							}

							//왼쪽 오른쪽
							if( (Math.abs( PLAYER_X- b.getBombX() ) < ( BOMB_SIZE+(BOMB_SIZE*i) )) &&  ( (Math.abs( PLAYER_Y- b.getBombX() ) ) < BOMB_SIZE ) ) {
								player = new ImageIcon(Main.class.getResource("/images/bazzi_dead.png")).getImage();
							}

						}
					}

				}



				//				for(Bomb b : bombList) {
				//					if(!b.isbFlag()) {
				//						System.out.println("터지지 않은 풍선의 bNum 값 도출 : " + b.getbNum());
				//					}
				//				}

				for(Bomb b : bombList) {
					if(!b.isbFlag()) {
						b.setbNum(b.getbNum()-flagCnt);
					}
				}

				for(Bomb b : bombList) {
					if(!b.isbFlag()) {
						if(b.getbNum()<0) {
							b.setbNum(b.getbNum()+1);
						}
					}
				}

				for(Bomb b : bombList) {
					if(!b.isbFlag()) {
						if(b.getbNum()<0) {
							b.setbNum(b.getbNum()+1);
						}
					}
				}

				System.out.println("현재 모든 Bomb클래스의 bNum 값이 "+flagCnt+" 만큼 감소하였습니다.");

				flagCnt=0;

				System.out.println("-------------------------------");

				for(Bomb b : bombList) {
					if(b.isbFlag()) {
						b.interrupt();
					}
				}

				sleep(500);
				bc= null; bl = null; br = null; bu = null; bd = null;
				cbFlag=true;



				System.out.println();
				System.out.println(bNum + " 번 째 Bomb 클래스에서 ct 값을 1 빼줍니다.\n#######################");


				ct--;

			}catch (InterruptedException e) {
				System.out.println(bNum +" 번 째 Bomb 클래스 interrupt 발생!");
				try {
					sleep(500);
					bc= null; bl = null; br = null; bu = null; bd = null;
					cbFlag=true;


					System.out.println();
					System.out.println(bNum + " 번 째 Bomb 클래스에서 ct 값을 1 빼줍니다.\n------------------------");

					ct--;

				}catch(Exception e1) {
					e1.printStackTrace();
				}

			}catch(Exception e) {
				e.printStackTrace();
			}

		}
		public boolean isCbFlag() {
			return cbFlag;
		}

		public void setCbFlag(boolean cbFlag) {
			this.cbFlag = cbFlag;
		}


		public boolean isbFlag() {
			return bFlag;
		}
		public void setbFlag(boolean bFlag) {
			this.bFlag = bFlag;
		}
		public Image getBc() {
			return bc;
		}

		public void setBc(Image bc) {
			this.bc = bc;
		}

		public Image getBl() {
			return bl;
		}

		public void setBl(Image bl) {
			this.bl = bl;
		}

		public Image getBr() {
			return br;
		}

		public void setBr(Image br) {
			this.br = br;
		}

		public Image getBu() {
			return bu;
		}

		public void setBu(Image bu) {
			this.bu = bu;
		}

		public Image getBd() {
			return bd;
		}

		public void setBd(Image bd) {
			this.bd = bd;
		}

		public int getBombX() {
			return bombX;
		}

		public void setBombX(int bombX) {
			this.bombX = bombX;
		}

		public int getBombY() {
			return bombY;
		}

		public void setBombY(int bombY) {
			this.bombY = bombY;
		}


		public int getbNum() {
			return bNum;
		}

		public void setbNum(int bNum) {
			this.bNum = bNum;
		}

		@Override
		public String toString() {
			return "Bomb [bc=" + bc + ", bl=" + bl + ", br=" + br + ", bu=" + bu + ", bd=" + bd + ", bombX=" + bombX
					+ ", bombY=" + bombY + ", bNum=" + bNum + ", bFlag=" + bFlag + ", cbFlag=" + cbFlag + "]";
		}




	}
	class BoxLocation {
		private int boxX;
		private int boxY;
		private Image box = new ImageIcon(Main.class.getResource("/images/cookie2.png")).getImage();


		public BoxLocation() {
		}


		public BoxLocation(int boxX, int boxY) {
			this.boxX = boxX;
			this.boxY = boxY;
		}

		public int getBoxX() {
			return boxX;
		}

		public void setBoxX(int boxX) {
			this.boxX = boxX;
		}

		public int getBoxY() {
			return boxY;
		}

		public void setBoxY(int boxY) {
			this.boxY = boxY;
		}

		public Image getBox() {
			return box;
		}

		public void setBox(Image box) {
			this.box = box;
		}
	}



	class item {
		private int itemX;
		private int itemY;
		private Image itemImage;
		private String itemName;
		public item() {
		}

		public item(int itemX, int itemY, Image itemImage, String itemName) {
			this.itemImage = itemImage;
			this.itemX = itemX;
			this.itemY = itemY;
			this.itemName = itemName;
		}

		public int getItemX() {
			return itemX;
		}

		public void setItemX(int itemX) {
			this.itemX = itemX;
		}

		public int getItemY() {
			return itemY;
		}

		public void setItemY(int itemY) {
			this.itemY = itemY;
		}

		public Image getItemImage() {
			return itemImage;
		}

		public void setItemImage(Image itemImage) {
			this.itemImage = itemImage;
		}

		public String getItemName() {
			return itemName;
		}

		public void setItemName(String itemName) {
			this.itemName = itemName;
		}


	}

	public void boxLocationMake() {

		boxL.add(new BoxLocation(320,40));
		boxL.add(new BoxLocation(360,40));
		boxL.add(new BoxLocation(460,40));
		boxL.add(new BoxLocation(500,40));
		boxL.add(new BoxLocation(540,40));
		boxL.add(new BoxLocation(620,40));

		boxL.add(new BoxLocation(120,80));
		boxL.add(new BoxLocation(160,80));
		boxL.add(new BoxLocation(200,80));
		boxL.add(new BoxLocation(280,80));

		boxL.add(new BoxLocation(480,80));
		boxL.add(new BoxLocation(520,80));
		boxL.add(new BoxLocation(560,80));
		boxL.add(new BoxLocation(600,80));
		boxL.add(new BoxLocation(640,80));


		boxL.add(new BoxLocation(120,200));
		boxL.add(new BoxLocation(160,200));
		boxL.add(new BoxLocation(200,200));
		boxL.add(new BoxLocation(240,200));
		boxL.add(new BoxLocation(280,200));
		boxL.add(new BoxLocation(320,200));
		boxL.add(new BoxLocation(360,200));
		boxL.add(new BoxLocation(400,200));
		boxL.add(new BoxLocation(440,200));
		boxL.add(new BoxLocation(480,200));
		boxL.add(new BoxLocation(520,200));
		boxL.add(new BoxLocation(560,200));
		boxL.add(new BoxLocation(600,200));

		boxL.add(new BoxLocation(0,400));
		boxL.add(new BoxLocation(40,400));
		boxL.add(new BoxLocation(80,400));
		boxL.add(new BoxLocation(160,400));
		boxL.add(new BoxLocation(200,400));
		
		boxL.add(new BoxLocation(620,400));
		boxL.add(new BoxLocation(680,400));
		boxL.add(new BoxLocation(720,400));
		

		boxL.add(new BoxLocation(80,440));
		boxL.add(new BoxLocation(160,440));
		boxL.add(new BoxLocation(200,440));
		boxL.add(new BoxLocation(240,440));
		boxL.add(new BoxLocation(320,440));
		boxL.add(new BoxLocation(360,440));
		boxL.add(new BoxLocation(460,440));
		boxL.add(new BoxLocation(500,440));



		
		

//		boxL.add(new BoxLocation(80,320));
//		boxL.add(new BoxLocation(160,320));
//		boxL.add(new BoxLocation(200,320));
//		boxL.add(new BoxLocation(240,320));
//		boxL.add(new BoxLocation(320,320));
//		boxL.add(new BoxLocation(360,320));
//		boxL.add(new BoxLocation(460,320));
//		boxL.add(new BoxLocation(500,320));

	}

	public static void main(String[] args) {
		new Main();
	}

}
