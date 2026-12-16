

var USERSAUTHDOCID = '';
var userdoc = localStorage.getItem('userDocId');
var userId = localStorage.getItem('UserId');



var renderleadusers = document.getElementById('renderleadusers');

document.getElementById('leaduserscollection').classList.add('d-none');
document.getElementById('showNoDataFound').classList.add('d-flex');
document.getElementById('showNoDataFound').classList.remove('d-none');


console.log(userdoc, userId);
firebase.firestore().collection('Userinfo').where('userID', '==', userId).get().then((querySnapshot) => {
    querySnapshot.forEach((doc) => {
        document.getElementById('User_Name').innerHTML = doc.data().userName;
        NO_Profile(doc.data().userProfilePic, doc.data().userName)
    })
})

var pageStatus = 0;
var paginationIndex = 0;
var tempData = [];
var orginalData = [];
var srNo = 0;
var QUERYLEAD = firebase.firestore().collection('LeadUsers').where('ownerId', '==', userId).orderBy('date', 'desc');

function renderLeadusers() {
    pageStatus = 0;
    paginationIndex = 0;
    tempData = [];
    orginalData = [];
    srNo = 0;

    QUERYLEAD = firebase.firestore().collection('LeadUsers').where('ownerId', '==', userId).orderBy('date', 'desc');

    QUERYLEAD.limit(10).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        $("#renderleadusers").html('');
        querySnapshot.forEach((doc) => {
            tempData.push({
                docid: doc.id,
                serno: srNo + 1,
                regdate: moment(doc.data().date.toDate()).format("DD/MM/YYYY"),
                ...doc.data()
            })
        })
    }).then(() => {
        if (tempData.length > 0) {
            orginalData[pageStatus] = tempData;
            console.log(orginalData);
            renderLeadUserTabluar(orginalData, pageStatus);
            document.getElementById('leaduserscollection').classList.remove('d-none');
            document.getElementById('showNoDataFound').classList.remove('d-flex');
            document.getElementById('showNoDataFound').classList.add('d-none');
        } else {
            document.getElementById('leaduserscollection').classList.add('d-none');
            document.getElementById('showNoDataFound').classList.add('d-flex');
            document.getElementById('showNoDataFound').classList.remove('d-none');
        }
    })
};
renderLeadusers();


function renderLeadUserTabluar(orginalData, pagestatus) {

    orginalData[pagestatus].forEach((data) => {
        $("#renderleadusers").append(`
            <tr id="parent-${data.docid}" >
                <td>${data.regdate}</td>
                <td>${data.userName}</td>
                <td>${data.shopId?.replace(/_/g, ' ').replace(/\b\w/g, c => c.toUpperCase())}</td>
                <td>${data.userContact}</td>
                <td>${data.productName}</td>
                <td>
                    <button type="button" class="btn btn-sm shadow-none rounded-0 btn-danger" id="${data.docid}" onclick="DeleteShop('${data.docid}')">
                        <i class="fas fa-trash-alt"></i>
                    </button>
                </td>
            </tr>
        `);
    })

}


function DeleteShop(id) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("LeadUsers").doc(id).delete().then(function () {

            document.getElementById(`parent-${id}`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    })
}


var PrevBt = document.getElementById('PrevBt');
var NextBt = document.getElementById('NextBt');

function nextPage() {
    tempData = [];
    tempIndex = 0;
    if (pageStatus === paginationIndex) {
        paginationIndex++;
        pageStatus++;
        QUERYLEAD.startAfter(lastVisible).limit(10)
            .get().then((querySnapshot) => {
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available");
                    return;
                }
                else {
                    $("#renderleadusers").html('');
                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                    querySnapshot.forEach((doc) => {
                        tempData.push({
                            docid: doc.id,
                            serno: srNo + 1,
                            regdate: moment(doc.data().date.toDate()).format("DD/MM/YYYY"),
                            ...doc.data()
                        })
                    })
                    orginalData[pageStatus] = tempData;
                    console.log(orginalData);
                    renderLeadUserTabluar(orginalData, pageStatus);
                }
            });
    }
    else {
        if (orginalData.length - 1 !== pageStatus) {
            $("#renderleadusers").html('');
            renderLeadUserTabluar(orginalData, pageStatus + 1);
            pageStatus++;
            NextBt.disabled = false;
        }
        else {
            NextBt.disabled = true;
            swal("There is no data is available")
        }
        console.log(orginalData)
        console.log(`pageStatus : ${pageStatus} , paginationIndex : ${paginationIndex}`)
    }
    PrevBt.disabled = false;

}

function previousPage() {
    NextBt.disabled = false;
    if (pageStatus > 0) {
        $("#renderleadusers").html('');
        pageStatus--;
        renderLeadUserTabluar(orginalData, pageStatus);
        if (orginalData.length === 1 && pageStatus === 0) {

            NextBt.disabled = true;
        } else {

            NextBt.disabled = false;
        }
    }
    if (pageStatus === 0) {
        PrevBt.disabled = true;
    }
}



function NO_Profile(params, params1) {
    if (params !== "") {

        document.getElementById("profile_pic").src = params;

    }
    else {
        var PriflePic;

        var english = /^[A-Za-z0-9]*$/;
        var check = params1

        if (english.test(check.charAt(0)) == true) {
            var UserName_Copy = (params1.match(/[a-zA-Z]/) || []).pop().toLowerCase();
            switch (UserName_Copy.charAt(0).toLowerCase()) {

                case 'a':
                    PriflePic = "./img/a.svg";
                    break;

                case 'b':
                    PriflePic = "./img/b.svg";
                    break;

                case 'c':
                    PriflePic = "./img/c.svg";
                    break;

                case 'd':
                    PriflePic = "./img/d.svg";
                    break;

                case 'e':
                    PriflePic = "./img/e.svg";
                    break;

                case 'f':
                    PriflePic = "./img/f.svg";
                    break;

                case 'g':
                    PriflePic = "./img/g.svg";
                    break;

                case 'h':
                    PriflePic = "./img/h.svg";
                    break;

                case 'i':
                    PriflePic = "./img/i.svg";
                    break;

                case 'j':
                    PriflePic = "./img/j.svg";
                    break;

                case 'k':
                    PriflePic = "./img/k.svg";
                    break;

                case 'l':
                    PriflePic = "./img/l.svg";
                    break;

                case 'm':
                    PriflePic = "./img/m.svg";
                    break;

                case 'n':
                    PriflePic = "./img/n.svg";
                    break;

                case 'o':
                    PriflePic = "./img/o.svg";
                    break;

                case 'p':
                    PriflePic = "./img/p.svg";
                    break;

                case 'q':
                    PriflePic = "./img/q.svg";
                    break;

                case 'r':
                    PriflePic = "./img/r.svg";
                    break;

                case 's':
                    PriflePic = "./img/s.svg";
                    break;

                case 't':
                    PriflePic = "./img/t.svg";
                    break;

                case 'u':
                    PriflePic = "./img/u.svg";
                    break;

                case 'v':
                    PriflePic = "./img/v.svg";
                    break;

                case 'w':
                    PriflePic = "./img/w.svg";
                    break;

                case 'x':
                    PriflePic = "./img/x.svg";
                    break;

                case 'y':
                    PriflePic = "./img/y.svg";
                    break;

                case 'z':
                    PriflePic = "./img/z.svg";
                    break;

            }
        }
        else {
            PriflePic = "./img/person.svg";
        }
        document.getElementById("profile_pic").src = PriflePic;

    }
}
